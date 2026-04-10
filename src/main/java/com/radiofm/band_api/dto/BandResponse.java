package com.radiofm.band_api.dto;

import java.util.List;

public record BandResponse(
        String id,
        String name,
        String image,
        String genre,
        String biography,
        Long numPlays,
        List<String> albums
) {}
