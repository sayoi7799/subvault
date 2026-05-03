package com.subvault.service;

import com.subvault.client.OpenSubtitlesClient;
import com.subvault.dto.SubtitleDownloadInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SubtitleService {

    private static final Logger log = LoggerFactory.getLogger(SubtitleService.class);
    private final OpenSubtitlesClient client;

    public SubtitleService(OpenSubtitlesClient client) {
        this.client = client;
    }

    public List<SubtitleDownloadInfo> getSubtitles(Long tmdbId, String languages) {
        var all = client.searchSubtitles(tmdbId, languages);
        // Keep only the best one per language
        var best = new LinkedHashMap<String, SubtitleDownloadInfo>();
        for (var info : all) {
            best.putIfAbsent(info.language(), info);
        }
        return new ArrayList<>(best.values());
    }

    public byte[] downloadSubtitle(long fileId) {
        return client.downloadSubtitle(fileId);
    }
}
