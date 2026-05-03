package com.subvault.dto;

public record SubtitleDownloadInfo(
        String language,
        String fileName,
        int downloadCount,
        long fileId
) {}
