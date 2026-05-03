package com.subvault.service;

import com.subvault.client.OpenSubtitlesClient;
import com.subvault.client.TmdbClient;
import com.subvault.dto.MovieItem;
import com.subvault.dto.TmdbResponses.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

@Service
public class MovieService {

    private static final Logger log = LoggerFactory.getLogger(MovieService.class);
    private final TmdbClient tmdb;
    private final OpenSubtitlesClient openSubtitles;

    // Lazy-loaded genre ID → name mapping
    private volatile Map<Integer, String> genreMap;

    public MovieService(TmdbClient tmdb, OpenSubtitlesClient openSubtitles) {
        this.tmdb = tmdb;
        this.openSubtitles = openSubtitles;
    }

    /**
     * Search or discover movies/TV shows.
     * Uses SearchItem data directly — no per-result detail calls.
     */
    public List<MovieItem> search(String query, List<String> languages, List<String> types, int page) {
        boolean wantMovie = types.isEmpty() || types.contains("movie");
        boolean wantTv = types.isEmpty() || types.contains("tv");

        Stream<SearchItem> items = Stream.empty();

        if (query != null && !query.isBlank()) {
            // keyword search
            if (wantMovie) items = Stream.concat(items, tmdb.searchMovie(query, page).results().stream());
            if (wantTv)    items = Stream.concat(items, tmdb.searchTv(query, page).results().stream());
        } else {
            // discover popular content by language
            var langs = languages.isEmpty() ? List.of("fr") : languages;
            for (var lang : langs) {
                if (wantMovie) items = Stream.concat(items, tmdb.discoverMovie(page, lang).results().stream());
                if (wantTv)    items = Stream.concat(items, tmdb.discoverTv(page, lang).results().stream());
            }
        }

        return items
                .filter(it -> it.id() != null)
                .distinct()
                .limit(20)
                .map(this::toItemFromSearch)
                .filter(Objects::nonNull)
                .filter(m -> matchLanguages(m, languages))
                .toList();
    }

    public MovieItem getById(Long id, String type) {
        // Detail view — do real OpenSubtitles lookup
        if ("tv".equals(type)) {
            return toItem(tmdb.getTv(id), "tv", true);
        }
        return toItem(tmdb.getMovie(id), "movie", true);
    }

    // -- build from search (no extra API calls) ----------------------------

    /**
     * Build MovieItem directly from search/discover results without
     * calling the detail endpoint for each item.  Saves ~20 proxy requests
     * per search and makes the list usable even on slow connections.
     */
    private MovieItem toItemFromSearch(SearchItem s) {
        try {
            boolean isTv = (s.mediaType() != null && s.mediaType().equals("tv"))
                    || (s.name() != null && s.title() == null);
            String type = isTv ? "tv" : "movie";
            String title = isTv ? s.name() : s.title();
            String originalTitle = isTv ? s.originalName() : s.originalTitle();
            String date = isTv ? s.firstAirDate() : s.releaseDate();

            var genres = s.genreIds() != null
                    ? s.genreIds().stream().map(id -> genreName(id)).filter(Objects::nonNull).toList()
                    : List.<String>of();

            var subtitles = inferSubtitles(s.originalLanguage(), List.of());

            return new MovieItem(
                    s.id(), title, originalTitle,
                    year(date), type,
                    image(s.posterPath()), image(s.backdropPath()),
                    s.overview(), genres, s.voteAverage(), subtitles
            );
        } catch (Exception e) {
            log.debug("Failed to map search item {}", s.id());
            return null;
        }
    }

    private String genreName(int id) {
        if (genreMap == null) {
            synchronized (this) {
                if (genreMap == null) {
                    var map = new HashMap<Integer, String>();
                    try {
                        for (var g : tmdb.movieGenres()) map.put(g.id(), g.name());
                        for (var g : tmdb.tvGenres())   map.putIfAbsent(g.id(), g.name());
                    } catch (Exception e) {
                        log.debug("Failed to load genres: {}", e.getMessage());
                    }
                    genreMap = map;
                }
            }
        }
        return genreMap.get(id);
    }

    // -- detail (keeps real subtitle lookup) -------------------------------

    private MovieItem toItem(MovieDetail m, String type, boolean realSubtitles) {
        List<String> subtitles = realSubtitles
                ? resolveSubtitles(m.id(), m.originalLanguage(), m.spokenLanguages())
                : inferSubtitles(m.originalLanguage(), m.spokenLanguages());
        return new MovieItem(
                m.id(), m.title(), m.originalTitle(),
                year(m.releaseDate()), type,
                image(m.posterPath()), image(m.backdropPath()),
                m.overview(),
                m.genres() != null ? m.genres().stream().map(Genre::name).toList() : List.of(),
                m.voteAverage(),
                subtitles
        );
    }

    private MovieItem toItem(TvDetail t, String type, boolean realSubtitles) {
        List<String> subtitles = realSubtitles
                ? resolveSubtitles(t.id(), t.originalLanguage(), t.spokenLanguages())
                : inferSubtitles(t.originalLanguage(), t.spokenLanguages());
        return new MovieItem(
                t.id(), t.name(), t.originalName(),
                year(t.firstAirDate()), type,
                image(t.posterPath()), image(t.backdropPath()),
                t.overview(),
                t.genres() != null ? t.genres().stream().map(Genre::name).toList() : List.of(),
                t.voteAverage(),
                subtitles
        );
    }

    // -- subtitle resolution -----------------------------------------------

    /**
     * Tries to get real subtitle languages from OpenSubtitles.
     * Falls back to inference if the API call fails or returns nothing.
     */
    private List<String> resolveSubtitles(Long tmdbId, String originalLang, List<SpokenLanguage> spoken) {
        try {
            Set<String> real = openSubtitles.getAvailableLanguages(tmdbId);
            if (!real.isEmpty()) {
                var result = new ArrayList<>(real);
                // Always include EN as widely available
                if (!result.contains("en")) result.add("en");
                return result;
            }
        } catch (Exception e) {
            log.debug("OpenSubtitles unavailable for TMDB {}: {}", tmdbId, e.getMessage());
        }
        return inferSubtitles(originalLang, spoken);
    }

    /**
     * Infer available subtitle languages from spoken_languages + original_language.
     * Used as fallback when OpenSubtitles has no data.
     */
    private List<String> inferSubtitles(String originalLang, List<SpokenLanguage> spoken) {
        if (spoken == null) spoken = List.of();
        var set = new LinkedHashSet<String>();

        // original language almost always has subtitles
        if (originalLang != null) {
            set.add(originalLang);
        }

        for (var sl : spoken) {
            var code = sl.code();
            if (code == null) continue;
            // zh has many sub-codes
            if (code.startsWith("zh")) set.add("zh");
            else if (Set.of("en", "fr", "ja", "ko", "de", "es", "it", "pt", "ru").contains(code)) set.add(code);
        }

        // always include English for broad international availability
        set.add("en");

        return new ArrayList<>(set);
    }

    private boolean matchLanguages(MovieItem m, List<String> wantedLangs) {
        if (wantedLangs == null || wantedLangs.isEmpty()) return true;
        return wantedLangs.stream().allMatch(l -> m.availableSubtitles().contains(l));
    }

    // -- helpers ----------------------------------------------------------

    private static String image(String path) {
        if (path == null || path.isBlank()) return "";
        return "https://image.tmdb.org/t/p/w500" + path;
    }

    private static int year(String date) {
        if (date == null || date.length() < 4) return 0;
        try { return Integer.parseInt(date.substring(0, 4)); }
        catch (NumberFormatException e) { return 0; }
    }
}
