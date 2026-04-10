package com.radiofm.band_api.dto;

import com.radiofm.band_api.model.SortField;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.domain.Sort;

@Value
@Builder
public class BandQuery {

    String search;

    String genre;

    Long minPlays;

    Long maxPlays;

    @Builder.Default
    SortField sortBy = SortField.NAME;

    @Builder.Default
    Sort.Direction sortDirection = Sort.Direction.ASC;

    @Min(0)
    @Builder.Default
    int page = 0;

    @Min(1)
    @Max(100)
    @Builder.Default
    int size = 10;
}
