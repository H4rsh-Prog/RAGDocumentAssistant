package com.h4rsh.ingestion_service.v1.dto;

import java.util.List;

public record IngestionRequest(
    String resourceUrl,
    String resourceName,
    List<String> optionalTags
) {

}
