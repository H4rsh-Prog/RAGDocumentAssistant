package com.h4rsh.ingestion_service.v1.repository.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "document", schema = "rda_schema")
public class DocumentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private String documentId;
    @Column(name = "name")
    private String documentName;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_document_tenant"))
    private TenantEntity ownerId;
    @Embedded
    private DocumentDetails documentDetails;
    // IngestionStatus status // TODO: Implement Status based Async Processing in
    // pipeline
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
