package com.radiofm.band_api.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SortField {
    NAME("name"),
    NUM_PLAYS("numPlays"),
    GENRE("genre");

    private final String value;

    SortField(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static SortField fromValue(String value) {
        for (SortField field : values()) {
            if (field.value.equalsIgnoreCase(value)) {
                return field;
            }
        }
        throw new IllegalArgumentException("Unknown sort field: " + value
                + ". Allowed: name, numPlays, genre");
    }
}
