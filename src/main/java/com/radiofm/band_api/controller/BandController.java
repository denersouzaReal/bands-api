package com.radiofm.band_api.controller;

import com.radiofm.band_api.dto.BandQuery;
import com.radiofm.band_api.dto.BandResponse;
import com.radiofm.band_api.dto.PagedResponse;
import com.radiofm.band_api.model.SortField;
import com.radiofm.band_api.service.BandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bands")
@RequiredArgsConstructor
@Validated
@Tag(name = "Bands", description = "API for managing music bands")
public class BandController {

    private final BandService bandService;

    @Operation(summary = "Search bands with filters, pagination and sorting")
    @GetMapping
    public ResponseEntity<PagedResponse<BandResponse>> getBands(

            @Parameter(description = "Search by band name")
            @RequestParam(required = false) String search,

            @Parameter(description = "Filter by genre")
            @RequestParam(required = false) String genre,

            @Parameter(description = "Minimum number of plays")
            @RequestParam(required = false) Long minPlays,

            @Parameter(description = "Maximum number of plays")
            @RequestParam(required = false) Long maxPlays,

            @Parameter(description = "Field to sort by")
            @RequestParam(defaultValue = "name") SortField sortBy,

            @Parameter(description = "Sort direction (ASC or DESC)")
            @RequestParam(defaultValue = "ASC") Sort.Direction sortDirection,

            @Parameter(description = "Page number (starting from 0)")
            @RequestParam(defaultValue = "0") @Min(0) int page,

            @Parameter(description = "Page size (max 100)")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        BandQuery query = BandQuery.builder()
                .search(search)
                .genre(genre)
                .minPlays(minPlays)
                .maxPlays(maxPlays)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .page(page)
                .size(size)
                .build();

        return ResponseEntity.ok(bandService.findBands(query));
    }

    @Operation(summary = "Get a band by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<BandResponse> getBandById(
            @Parameter(description = "Band ID", example = "123")
            @PathVariable String id
    ) {
        return bandService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get all available genres")
    @GetMapping("/genres")
    public ResponseEntity<List<String>> getGenres() {
        return ResponseEntity.ok(bandService.findAllGenres());
    }

    @Operation(summary = "Get top bands by popularity")
    @GetMapping("/top")
    public ResponseEntity<List<BandResponse>> getTopBands(
            @Parameter(description = "Number of top bands to return")
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit
    ) {
        return ResponseEntity.ok(bandService.getTopBands(limit));
    }

    @Operation(summary = "Refresh bands cache")
    @PostMapping("/cache/refresh")
    public ResponseEntity<Void> refreshCache() {
        bandService.refreshCache();
        return ResponseEntity.noContent().build();
    }
}