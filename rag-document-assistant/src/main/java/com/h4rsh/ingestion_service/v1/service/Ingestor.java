package com.h4rsh.ingestion_service.v1.service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequestStructure;

public interface Ingestor {
    public void ingest(IngestionRequestStructure ingestiionRequestStructure);
}
