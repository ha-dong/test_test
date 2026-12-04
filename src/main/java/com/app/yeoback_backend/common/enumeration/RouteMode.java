package com.app.yeoback_backend.common.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 동선 이동 수단: 자동차 · 도보 · 대중교통 (프론트 map/core/types.ts 의 RouteMode 와 같은 값) */
public enum RouteMode {
    CAR("car"), WALK("walk"), TRANSIT("transit");

    private final String value;

    private static final Map<String, RouteMode> VALUE_MAP =
            Arrays.stream(RouteMode.values()).collect(Collectors.toMap(RouteMode::getValue, Function.identity()));

    RouteMode(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /** 소문자 값 → enum (없으면 null) */
    @JsonCreator
    public static RouteMode from(String value) {
        return value == null ? null : VALUE_MAP.get(value.trim().toLowerCase());
    }
}
