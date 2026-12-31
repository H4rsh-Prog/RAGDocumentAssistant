package com.h4rsh.ingestion_service.v1.service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;

public interface IngestionService {
    public void ingest(IngestionRequest request, String authHeader);
}
