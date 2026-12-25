package com.h4rsh.ingestion_service.v1.dto;

public record RetrievalRequest(
    String query,
    int topK
) {

}
