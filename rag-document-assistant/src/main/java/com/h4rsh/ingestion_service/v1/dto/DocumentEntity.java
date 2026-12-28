package com.h4rsh.ingestion_service.v1.dto;

import java.time.LocalDateTime;

public class DocumentEntity {
    String documentId;
    String ownerId;
    DocumentDetails documentDetails;
    //IngestionStatus status            // TODO: Implement Status based Async Processing in pipeline
    String contentHash;

    public class DocumentDetails {
        long fileSizeInBytes;
        LocalDateTime createdAt;
        LocalDateTime updatedAt;
    }
    public class EmbeddingDetails {
        String model;
        //EmbeddingDimension dimension  // TODO: Finalize chunking structure
        long pipelineVersion;
    }
}
