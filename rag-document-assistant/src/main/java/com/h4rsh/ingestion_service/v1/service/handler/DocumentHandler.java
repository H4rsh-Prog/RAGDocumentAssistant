package com.h4rsh.ingestion_service.v1.service.handler;

import java.util.Optional;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.h4rsh.ingestion_service.v1.repository.DocumentRepository;
import com.h4rsh.ingestion_service.v1.repository.TenantRepository;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity.DocumentDetails;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity.EmbeddingDetails;
import com.h4rsh.ingestion_service.v1.repository.entity.TenantEntity;

@Service
public class DocumentHandler {
    private final TenantRepository tenantRepository;
    private final DocumentRepository documentRepository;

    private final String EMBEDDING_MODEL;
    private final String PIPELINE_VERSION;

    public DocumentHandler(TenantRepository tenantRepository,
            @Value("${spring.ai.ollama.embedding.model}") String EMBEDDING_MODEL,
            @Value("${pipeline.version}") String PIPELINE_VERSION, DocumentRepository documentRepository) {
        this.tenantRepository = tenantRepository;
        this.documentRepository = documentRepository;
        this.EMBEDDING_MODEL = EMBEDDING_MODEL;
        this.PIPELINE_VERSION = PIPELINE_VERSION;
    }

    @Transactional
    public DocumentEntity processDocument(Document document, String documentName, String tenantId) {
        String data = document.getText();
        Optional<TenantEntity> tenant = tenantRepository.findById(tenantId);

        DocumentDetails documentDetails = new DocumentDetails();
        documentDetails.setFileSizeInBytes(data.length());

        EmbeddingDetails embeddingDetails = new EmbeddingDetails();
        embeddingDetails.setModel(EMBEDDING_MODEL);
        embeddingDetails.setPipelineVersion(PIPELINE_VERSION);

        DocumentEntity entity = new DocumentEntity();
        entity.setDocumentId(UUID.randomUUID().toString());
        entity.setDocumentName(documentName);
        entity.setOwner(tenant.get());
        entity.setDocumentDetails(documentDetails);
        entity.setEmbeddingDetails(embeddingDetails);
        entity.setContentHash(data.hashCode());

        documentRepository.save(entity);    // TRANSACTION SHOULD CASCADE TO TENANT TABLE AND ALSO UPDATE THE COLLECTION OF DOCUMENTS
        return entity;
    }
}
