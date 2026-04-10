package com.radiofm.band_api.repository;

import com.radiofm.band_api.model.Band;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class BandRepository {

    private static final String CACHE_NAME = "bands";
    private static final String CACHE_KEY = "'all'";
    private static final String RESILIENCE_INSTANCE = "bandsApi";

    private final WebClient webClient;

    @Value("${upstream.bands.url}")
    private String upstreamUrl;


    @Cacheable(value = CACHE_NAME, key = CACHE_KEY)
    public List<Band> findAll() {

        List<Band> bands = webClient.get()
                .uri(upstreamUrl)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Band>>() {})
                .block();

        List<Band> result = bands != null ? Collections.unmodifiableList(bands) : List.of();
        return result;
    }



    @CacheEvict(value = CACHE_NAME, key = CACHE_KEY)
    @Scheduled(fixedRateString = "${cache.bands.ttl-seconds:300}000")
    public void evictCache() {

    }


}
