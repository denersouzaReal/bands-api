package com.radiofm.band_api.service;

import com.radiofm.band_api.dto.BandQuery;
import com.radiofm.band_api.dto.BandResponse;
import com.radiofm.band_api.dto.GenreStats;
import com.radiofm.band_api.dto.PagedResponse;

import java.util.List;
import java.util.Optional;

public interface BandService  {


    PagedResponse<BandResponse> findBands(BandQuery query);


    Optional<BandResponse> findById(String id);


    List<String> findAllGenres();

    List<GenreStats> getGenreStats();


    List<BandResponse> getTopBands(int limit);


    void refreshCache();
}
