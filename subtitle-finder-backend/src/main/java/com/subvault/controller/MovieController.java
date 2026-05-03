package com.subvault.controller;

import com.subvault.dto.MovieItem;
import com.subvault.dto.SubtitleDownloadInfo;
import com.subvault.service.MovieService;
import com.subvault.service.SubtitleService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MovieController {

    private final MovieService service;
    private final SubtitleService subtitleService;

    public MovieController(MovieService service, SubtitleService subtitleService) {
        this.service = service;
        this.subtitleService = subtitleService;
    }

    @GetMapping("/movies")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "") List<String> languages,
            @RequestParam(required = false, defaultValue = "") List<String> types,
            @RequestParam(required = false, defaultValue = "1") int page
    ) {
        List<MovieItem> results = service.search(query, languages, types, page);
        return ResponseEntity.ok(Map.of(
                "results", results,
                "total", results.size(),
                "page", page
        ));
    }

    @GetMapping("/movies/{id}")
    public ResponseEntity<MovieItem> detail(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "movie") String type
    ) {
        MovieItem item = service.getById(id, type);
        return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
    }

    @GetMapping("/movies/{id}/subtitles")
    public ResponseEntity<List<SubtitleDownloadInfo>> subtitles(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "zh,fr") String languages
    ) {
        List<SubtitleDownloadInfo> subs = subtitleService.getSubtitles(id, languages);
        return ResponseEntity.ok(subs);
    }

    @GetMapping("/subtitles/download/{fileId}")
    public ResponseEntity<?> downloadSubtitle(@PathVariable long fileId) {
        try {
            byte[] content = subtitleService.downloadSubtitle(fileId);
            String filename = "subtitle_" + fileId + ".srt";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename(filename, StandardCharsets.UTF_8)
                    .build());

            return ResponseEntity.ok().headers(headers).body(content);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "error", "字幕下载失败",
                            "detail", e.getMessage()
                    ));
        }
    }
}
