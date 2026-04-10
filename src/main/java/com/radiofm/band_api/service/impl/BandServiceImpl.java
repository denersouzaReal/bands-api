package com.radiofm.band_api.service.impl;

import com.radiofm.band_api.dto.BandQuery;
import com.radiofm.band_api.dto.BandResponse;
import com.radiofm.band_api.dto.GenreStats;
import com.radiofm.band_api.dto.PagedResponse;
import com.radiofm.band_api.model.Band;
import com.radiofm.band_api.model.SortField;
import com.radiofm.band_api.repository.BandRepository;
import com.radiofm.band_api.service.BandService;
import com.radiofm.band_api.util.BandMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class BandServiceImpl implements BandService {
    private final BandRepository bandRepository;

    @Override
    public PagedResponse<BandResponse> findBands(BandQuery query) {

        List<BandResponse> filtered = bandRepository.findAll().stream()
                .filter(band -> matchesSearch(band, query.getSearch()))
                .filter(band -> matchesGenre(band, query.getGenre()))
                .filter(band -> matchesMinPlays(band, query.getMinPlays()))
                .filter(band -> matchesMaxPlays(band, query.getMaxPlays()))
                .sorted(buildComparator(query.getSortBy(), query.getSortDirection()))
                .map(BandMapper::toResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(filtered, query.getPage(), query.getSize());
    }

    @Override
    public Optional<BandResponse> findById(String id) {
        return bandRepository.findAll().stream()
                .filter(band -> id.equals(band.getId()))
                .findFirst()
                .map(BandMapper::toResponse);
    }

    @Override
    public List<String> findAllGenres() {
        return bandRepository.findAll().stream()
                .map(Band::getGenre)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<GenreStats> getGenreStats() {
        Map<String, List<Band>> byGenre = bandRepository.findAll().stream()
                .filter(band -> StringUtils.hasText(band.getGenre()))
                .collect(Collectors.groupingBy(band -> band.getGenre().toLowerCase()));

        return byGenre.entrySet().stream()
                .map(entry -> {
                    List<Band> bands = entry.getValue();
                    long totalPlays = bands.stream()
                            .mapToLong(b -> b.getNumPlays() != null ? b.getNumPlays() : 0L)
                            .sum();
                    double averagePlays = bands.isEmpty() ? 0 :
                            (double) totalPlays / bands.size();

                    return new GenreStats(
                            entry.getKey(),
                            bands.size(),
                            totalPlays,
                            Math.round(averagePlays * 100.0) / 100.0
                    );
                })
                .sorted(Comparator.comparingLong(GenreStats::totalPlays).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<BandResponse> getTopBands(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        return bandRepository.findAll().stream()
                .filter(band -> band.getNumPlays() != null)
                .sorted(Comparator.comparingLong(Band::getNumPlays).reversed())
                .limit(safeLimit)
                .map(BandMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void refreshCache() {
        bandRepository.evictCache();
        bandRepository.findAll(); // pre-warm
    }

    private boolean matchesSearch(Band band, String search) {
        if (!StringUtils.hasText(search)) {
            return true;
        }
        String term = search.toLowerCase().trim();
        return (StringUtils.hasText(band.getName()) && band.getName().toLowerCase().contains(term))
                || (StringUtils.hasText(band.getGenre()) && band.getGenre().toLowerCase().contains(term))
                || (StringUtils.hasText(band.getBiography()) && band.getBiography().toLowerCase().contains(term));
    }

    private boolean matchesGenre(Band band, String genre) {
        if (!StringUtils.hasText(genre)) {
            return true;
        }
        return StringUtils.hasText(band.getGenre())
                && band.getGenre().equalsIgnoreCase(genre.trim());
    }

    private boolean matchesMinPlays(Band band, Long minPlays) {
        if (minPlays == null) return true;
        return band.getNumPlays() != null && band.getNumPlays() >= minPlays;
    }

    private boolean matchesMaxPlays(Band band, Long maxPlays) {
        if (maxPlays == null) return true;
        return band.getNumPlays() != null && band.getNumPlays() <= maxPlays;
    }

    private Comparator<Band> buildComparator(SortField sortBy, Sort.Direction direction) {
        Comparator<Band> comparator = switch (sortBy) {
            case NAME -> Comparator.comparing(
                    band -> band.getName() != null ? band.getName().toLowerCase() : "",
                    Comparator.naturalOrder()
            );
            case NUM_PLAYS -> Comparator.comparingLong(
                    band -> band.getNumPlays() != null ? band.getNumPlays() : 0L
            );
            case GENRE -> Comparator.comparing(
                    band -> band.getGenre() != null ? band.getGenre().toLowerCase() : "",
                    Comparator.naturalOrder()
            );
        };

        return direction == Sort.Direction.DESC ? comparator.reversed() : comparator;
    }

}
