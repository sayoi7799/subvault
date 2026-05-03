package com.subvault.client;

import com.subvault.config.OpenSubtitlesProperties;
import com.subvault.config.TmdbProperties;
import com.subvault.dto.OpenSubtitlesResponses.DownloadRequest;
import com.subvault.dto.OpenSubtitlesResponses.DownloadResponse;
import com.subvault.dto.OpenSubtitlesResponses.SubtitleSearchResponse;
import com.subvault.dto.SubtitleDownloadInfo;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OpenSubtitlesClient {

    private static final Logger log = LoggerFactory.getLogger(OpenSubtitlesClient.class);
    private final OpenSubtitlesProperties props;
    private final TmdbProperties tmdbProps;
    private RestClient restClient;

    // Simple cache: TMDB ID → available language codes
    private final Map<Long, Set<String>> subtitleCache = new ConcurrentHashMap<>();

    // Separate client for file downloads (no base URL, uses temp links)
    private RestClient downloadClient;

    public OpenSubtitlesClient(OpenSubtitlesProperties props, TmdbProperties tmdbProps) {
        this.props = props;
        this.tmdbProps = tmdbProps;
    }

    @PostConstruct
    void init() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(8_000);
        factory.setReadTimeout(10_000);

        // Use same proxy as TMDB client
        var proxyCfg = tmdbProps.proxy();
        if (proxyCfg != null && proxyCfg.host() != null && !proxyCfg.host().isBlank()) {
            factory.setProxy(new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(proxyCfg.host(), proxyCfg.port())));
            log.info("OpenSubtitles client using proxy {}:{}", proxyCfg.host(), proxyCfg.port());
        }

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(props.baseUrl())
                .defaultHeader("Api-Key", props.apiKey())
                .defaultHeader("User-Agent", "SubVault v1.0")
                .build();

        // Download client — no base URL, uses temp links from OpenSubtitles
        var dlFactory = new SimpleClientHttpRequestFactory();
        dlFactory.setConnectTimeout(8_000);
        dlFactory.setReadTimeout(15_000);
        if (proxyCfg != null && proxyCfg.host() != null && !proxyCfg.host().isBlank()) {
            dlFactory.setProxy(new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(proxyCfg.host(), proxyCfg.port())));
        }
        this.downloadClient = RestClient.builder()
                .requestFactory(dlFactory)
                .build();
    }

    /**
     * Get available subtitle languages for a TMDB movie/TV ID.
     * Results are cached in-memory.
     */
    public Set<String> getAvailableLanguages(Long tmdbId) {
        return subtitleCache.computeIfAbsent(tmdbId, this::fetchLanguages);
    }

    private Set<String> fetchLanguages(Long tmdbId) {
        Set<String> langs = new LinkedHashSet<>();
        try {
            int[] pageRef = {1};
            while (true) {
                int currentPage = pageRef[0];
                var response = restClient.get()
                        .uri(uri -> uri.path("/subtitles")
                                .queryParam("tmdb_id", tmdbId)
                                .queryParam("languages", "zh,fr,en")
                                .queryParam("page", currentPage)
                                .build())
                        .retrieve()
                        .body(SubtitleSearchResponse.class);

                if (response == null || response.data() == null) break;

                for (var item : response.data()) {
                    var attrs = item.attributes();
                    if (attrs != null && attrs.language() != null) {
                        langs.add(attrs.language());
                    }
                }

                if (pageRef[0] >= response.totalPages()) break;
                pageRef[0]++;
            }
        } catch (Exception e) {
            log.debug("OpenSubtitles lookup failed for TMDB {}: {}", tmdbId, e.getMessage());
        }
        return langs;
    }

    /**
     * Search subtitles for a TMDB ID and return download info.
     */
    public List<SubtitleDownloadInfo> searchSubtitles(Long tmdbId, String languages) {
        List<SubtitleDownloadInfo> results = new ArrayList<>();
        try {
            int[] pageRef = {1};
            while (true) {
                int currentPage = pageRef[0];
                var response = restClient.get()
                        .uri(uri -> uri.path("/subtitles")
                                .queryParam("tmdb_id", tmdbId)
                                .queryParam("languages", languages)
                                .queryParam("page", currentPage)
                                .build())
                        .retrieve()
                        .body(SubtitleSearchResponse.class);

                if (response == null || response.data() == null) break;

                for (var item : response.data()) {
                    var attrs = item.attributes();
                    if (attrs == null) continue;

                    long fileId = attrs.files() != null && !attrs.files().isEmpty()
                            ? attrs.files().get(0).fileId() : 0;

                    results.add(new SubtitleDownloadInfo(
                            attrs.language(),
                            attrs.files() != null && !attrs.files().isEmpty()
                                    ? attrs.files().get(0).fileName() : "unknown",
                            attrs.downloadCount(),
                            fileId
                    ));
                }

                if (pageRef[0] >= response.totalPages()) break;
                pageRef[0]++;
            }
        } catch (Exception e) {
            log.debug("OpenSubtitles search failed for TMDB {}: {}", tmdbId, e.getMessage());
        }
        return results;
    }

    /**
     * Download subtitle file content by file ID.
     * POSTs to /download to get a temp link, then GETs the actual file.
     */
    public byte[] downloadSubtitle(long fileId) {
        // Try GET /download/{fileId} first (less likely to be blocked by Cloudflare)
        DownloadResponse downloadResp = null;
        String primaryError = null;

        try {
            downloadResp = restClient.get()
                    .uri("/download/{fileId}", fileId)
                    .retrieve()
                    .onStatus(s -> !s.is2xxSuccessful(), (req, res) -> {
                        // ignore — fall through to POST
                    })
                    .body(DownloadResponse.class);
        } catch (Exception e) {
            log.debug("GET download failed for file {}: {}", fileId, e.getMessage());
        }

        // Fallback: POST /download with JSON body
        if (downloadResp == null || downloadResp.link() == null || downloadResp.link().isBlank()) {
            try {
                downloadResp = restClient.post()
                        .uri("/download")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new DownloadRequest(fileId))
                        .retrieve()
                        .onStatus(s -> !s.is2xxSuccessful(), (req, res) -> {
                            byte[] body = res.getBody().readAllBytes();
                            String bodyStr = new String(body);
                            log.error("OpenSubtitles POST download failed: status={}, body={}",
                                    res.getStatusCode(), bodyStr);
                            throw new RuntimeException(res.getStatusCode() + " - " + bodyStr);
                        })
                        .body(DownloadResponse.class);
            } catch (Exception e) {
                primaryError = e.getMessage();
                log.error("Failed to get download link for file {}: {}", fileId, primaryError);
            }
        }

        if (downloadResp == null || downloadResp.link() == null || downloadResp.link().isBlank()) {
            String msg = "OpenSubtitles 服务暂时不可用，请稍后重试";
            if (primaryError != null) msg += "（" + primaryError + "）";
            throw new RuntimeException(msg);
        }

        log.info("Downloading subtitle file {}: {}", fileId, downloadResp.fileName());

        // Step 2: GET the actual file content (through proxy)
        try {
            byte[] content = downloadClient.get()
                    .uri(downloadResp.link())
                    .retrieve()
                    .onStatus(s -> !s.is2xxSuccessful(), (req, res) -> {
                        throw new RuntimeException("Subtitle file download failed: " + res.getStatusCode());
                    })
                    .body(byte[].class);

            if (content == null || content.length == 0) {
                throw new RuntimeException("Empty subtitle file for " + fileId);
            }

            return content;
        } catch (Exception e) {
            log.error("Failed to download subtitle file {}: {}", fileId, e.getMessage());
            throw new RuntimeException("File download failed: " + e.getMessage());
        }
    }
}
