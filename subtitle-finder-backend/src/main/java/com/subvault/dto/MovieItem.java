package com.subvault.dto;

import java.util.List;

public record MovieItem(
        Long id,
        String title,
        String originalTitle,
        int year,
        String type,
        String poster,
        String backdrop,
        String description,
        List<String> genres,
        double rating,
        List<String> availableSubtitles
) {}
