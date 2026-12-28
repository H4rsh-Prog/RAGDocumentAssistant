package com.h4rsh.ingestion_service.v1.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DocumentEntity {
    private String documentId;
    private String documentName;
    private String ownerId;
    private DocumentDetails documentDetails;
    //IngestionStatus status            // TODO: Implement Status based Async Processing in pipeline
    private EmbeddingDetails embeddingDetails;
    private int contentHash;
    //AcessControlDetails aclDetails;   // TODO: Implement ACL Auth
    
    @Data
    public static class DocumentDetails {
        private long fileSizeInBytes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
    @Data
    public static class EmbeddingDetails {
        private String model;
        //EmbeddingDimension dimension  // TODO: Finalize chunking structure
        private String pipelineVersion;
    }
}
