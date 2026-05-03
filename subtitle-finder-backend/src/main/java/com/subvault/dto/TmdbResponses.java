package com.subvault.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class TmdbResponses {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SearchResponse(
            int page,
            List<SearchItem> results,
            @JsonProperty("total_pages") int totalPages,
            @JsonProperty("total_results") int totalResults
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SearchItem(
            Long id,
            String title,
            String name,
            @JsonProperty("original_title") String originalTitle,
            @JsonProperty("original_name") String originalName,
            @JsonProperty("release_date") String releaseDate,
            @JsonProperty("first_air_date") String firstAirDate,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("backdrop_path") String backdropPath,
            String overview,
            @JsonProperty("genre_ids") List<Integer> genreIds,
            @JsonProperty("vote_average") double voteAverage,
            @JsonProperty("original_language") String originalLanguage,
            @JsonProperty("media_type") String mediaType
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MovieDetail(
            Long id,
            String title,
            @JsonProperty("original_title") String originalTitle,
            @JsonProperty("release_date") String releaseDate,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("backdrop_path") String backdropPath,
            String overview,
            List<Genre> genres,
            @JsonProperty("vote_average") double voteAverage,
            @JsonProperty("original_language") String originalLanguage,
            @JsonProperty("spoken_languages") List<SpokenLanguage> spokenLanguages
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TvDetail(
            Long id,
            String name,
            @JsonProperty("original_name") String originalName,
            @JsonProperty("first_air_date") String firstAirDate,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("backdrop_path") String backdropPath,
            String overview,
            List<Genre> genres,
            @JsonProperty("vote_average") double voteAverage,
            @JsonProperty("original_language") String originalLanguage,
            @JsonProperty("spoken_languages") List<SpokenLanguage> spokenLanguages,
            @JsonProperty("number_of_seasons") int numberOfSeasons
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Genre(int id, String name) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SpokenLanguage(
            @JsonProperty("iso_639_1") String code,
            @JsonProperty("english_name") String englishName,
            String name
    ) {}
}
