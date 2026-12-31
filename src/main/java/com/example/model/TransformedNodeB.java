package com.example.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record TransformedNodeB(
        Map<String, String> rawData,
        NodeBData data,
        String sourceLocation
) {
    public TransformedNodeB {
        rawData = Collections.unmodifiableMap(
                new LinkedHashMap<>(rawData)
        );
    }
}
