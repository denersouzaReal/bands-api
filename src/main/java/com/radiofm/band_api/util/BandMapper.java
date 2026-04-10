package com.radiofm.band_api.util;

import com.radiofm.band_api.dto.BandResponse;
import com.radiofm.band_api.model.Band;
import lombok.experimental.UtilityClass;

@UtilityClass
public class BandMapper {

    public static BandResponse toResponse(Band band) {
        return new BandResponse(
                band.getId(),
                band.getName(),
                band.getImage(),
                band.getGenre(),
                band.getBiography(),
                band.getNumPlays(),
                band.getAlbums()
        );
    }
}
