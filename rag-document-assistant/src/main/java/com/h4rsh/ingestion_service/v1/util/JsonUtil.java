package com.h4rsh.ingestion_service.v1.util;

import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;

@Component
public class JsonUtil {
    private final ObjectMapper canonicalMapper;

    public JsonUtil(ObjectMapper objectMapper) {
        canonicalMapper = objectMapper.rebuild()
                .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                .build();
    }

    public String toCanonicalJson(Object value) {
        try {
            return canonicalMapper.writeValueAsString(value);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("Failed to convert object to canonical JSON", exception);
        }
    }
}
