package com.subvault.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class OpenSubtitlesResponses {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubtitleSearchResponse(
            @JsonProperty("total_pages") int totalPages,
            @JsonProperty("total_count") int totalCount,
            @JsonProperty("per_page") int perPage,
            int page,
            List<SubtitleData> data
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubtitleData(
            String id,
            String type,
            SubtitleAttributes attributes
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubtitleAttributes(
            String language,
            @JsonProperty("download_count") int downloadCount,
            @JsonProperty("hearing_impaired") boolean hearingImpaired,
            @JsonProperty("machine_translated") boolean machineTranslated,
            @JsonProperty("ai_translated") boolean aiTranslated,
            @JsonProperty("feature_details") FeatureDetails featureDetails,
            List<SubtitleFile> files
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SubtitleFile(
            @JsonProperty("file_id") long fileId,
            @JsonProperty("cd_number") int cdNumber,
            @JsonProperty("file_name") String fileName
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FeatureDetails(
            @JsonProperty("feature_id") int featureId,
            @JsonProperty("feature_type") String featureType,
            int year,
            String title
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DownloadResponse(
            String link,
            @JsonProperty("file_name") String fileName,
            int requests,
            int remaining,
            String message
    ) {}

    public record DownloadRequest(@JsonProperty("file_id") long fileId) {}
}
