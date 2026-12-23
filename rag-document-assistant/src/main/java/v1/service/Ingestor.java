package v1.service;

import v1.dto.IngestionRequestStructure;

public interface Ingestor {
    public void ingest(IngestionRequestStructure ingestiionRequestStructure);
}
