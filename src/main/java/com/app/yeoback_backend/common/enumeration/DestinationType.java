package com.app.yeoback_backend.common.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 여행지 타입 (DB: destination_type) : country 나라 (해외 여행지 · 출발지) / city 국내 도시 (국내 여행지) */
public enum DestinationType {
    COUNTRY("country"), CITY("city");

    private final String value;

    private static final Map<String, DestinationType> VALUE_MAP =
            Arrays.stream(DestinationType.values()).collect(Collectors.toMap(DestinationType::getValue, Function.identity()));

    DestinationType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static DestinationType from(String value) {
        return value == null ? null : VALUE_MAP.get(value.trim().toLowerCase());
    }
}
