package com.radiofm.band_api.dto;

import lombok.Builder;
import lombok.Value;

public record GenreStats(
        String genre,
        long bandCount,
        long totalPlays,
        double averagePlays
) {}
