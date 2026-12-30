package com.h4rsh.ingestion_service.v1.dto;

public record HmacRequest(
    String endpoint,
    String method,
    String tenant,
    String payload
) {
    
}
