package com.h4rsh.ingestion_service.v1.repository.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(
    name = "document",
    schema = "rda_schema")
public class DocumentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private String documentId;
    @Column(name = "name")
    private String documentName;
    @Column(name = "owner_id")
    private String ownerId;
    @Embedded
    private DocumentDetails documentDetails;
    // IngestionStatus status // TODO: Implement Status based Async Processing in pipeline
    @Embedded
    private EmbeddingDetails embeddingDetails;
    @Column(name = "content_hash")
    private int contentHash;
    // AcessControlDetails aclDetails; // TODO: Implement ACL Auth

    @Data
    @Embeddable
    public static class DocumentDetails {
        @Column(name = "file_size")
        private long fileSizeInBytes;
        @Column(name = "created_at", nullable = false, insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
        private LocalDateTime createdAt;
        @Column(name = "updated_at", nullable = false, insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
        private LocalDateTime updatedAt;
    }

    @Data
    @Embeddable
    public static class EmbeddingDetails {
        @Column(name = "model")
        private String model;
        // EmbeddingDimension dimension // TODO: Finalize chunking structure
        @Column(name = "pipeline_version")
        private String pipelineVersion;
    }
}
