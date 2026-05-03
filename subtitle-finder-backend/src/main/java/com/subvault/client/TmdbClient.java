package com.subvault.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.subvault.config.TmdbProperties;
import com.subvault.dto.TmdbResponses.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.List;

@Component
public class TmdbClient {

    private static final Logger log = LoggerFactory.getLogger(TmdbClient.class);
    private final TmdbProperties props;
    private RestClient restClient;

    public TmdbClient(TmdbProperties props) {
        this.props = props;
    }

    @PostConstruct
    void init() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(15_000);

        var proxyCfg = props.proxy();
        if (proxyCfg != null && proxyCfg.host() != null && !proxyCfg.host().isBlank()) {
            factory.setProxy(new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(proxyCfg.host(), proxyCfg.port())));
            log.info("TMDB client using proxy {}:{}", proxyCfg.host(), proxyCfg.port());
        }

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(props.baseUrl())
                .build();
    }

    // -- search -----------------------------------------------------------

    public SearchResponse searchMovie(String query, int page) {
        return restClient.get()
                .uri(uri -> uri.path("/search/movie")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .queryParam("query", query)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(SearchResponse.class);
    }

    public SearchResponse searchTv(String query, int page) {
        return restClient.get()
                .uri(uri -> uri.path("/search/tv")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .queryParam("query", query)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(SearchResponse.class);
    }

    // -- discover ---------------------------------------------------------

    public SearchResponse discoverMovie(int page, String language) {
        return restClient.get()
                .uri(uri -> uri.path("/discover/movie")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .queryParam("with_original_language", language)
                        .queryParam("sort_by", "popularity.desc")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(SearchResponse.class);
    }

    public SearchResponse discoverTv(int page, String language) {
        return restClient.get()
                .uri(uri -> uri.path("/discover/tv")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .queryParam("with_original_language", language)
                        .queryParam("sort_by", "popularity.desc")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(SearchResponse.class);
    }

    // -- detail -----------------------------------------------------------

    public MovieDetail getMovie(Long id) {
        return restClient.get()
                .uri(uri -> uri.path("/movie/{id}")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .build(id))
                .retrieve()
                .body(MovieDetail.class);
    }

    public TvDetail getTv(Long id) {
        return restClient.get()
                .uri(uri -> uri.path("/tv/{id}")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .build(id))
                .retrieve()
                .body(TvDetail.class);
    }

    // -- genres -----------------------------------------------------------

    public List<Genre> movieGenres() {
        var r = restClient.get()
                .uri(uri -> uri.path("/genre/movie/list")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .build())
                .retrieve()
                .body(GenreListResponse.class);
        return r != null ? r.genres() : List.of();
    }

    public List<Genre> tvGenres() {
        var r = restClient.get()
                .uri(uri -> uri.path("/genre/tv/list")
                        .queryParam("api_key", props.apiKey())
                        .queryParam("language", "fr")
                        .build())
                .retrieve()
                .body(GenreListResponse.class);
        return r != null ? r.genres() : List.of();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GenreListResponse(List<Genre> genres) {}
}
