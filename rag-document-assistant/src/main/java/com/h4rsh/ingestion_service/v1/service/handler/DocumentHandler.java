package com.h4rsh.ingestion_service.v1.service.handler;

import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity.DocumentDetails;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity.EmbeddingDetails;

@Service
public class DocumentHandler {

    @Value("${spring.ai.ollama.embedding.model}") String EMBEDDING_MODEL;
    @Value("${pipeline.version}") String PIPELINE_VERSION;

    public DocumentEntity processDocument(Document document, String documentName) {
        String data = document.getText();
        
        DocumentDetails documentDetails = new DocumentDetails();
        documentDetails.setFileSizeInBytes(data.length());

        EmbeddingDetails embeddingDetails = new EmbeddingDetails();
        embeddingDetails.setModel(EMBEDDING_MODEL);
        embeddingDetails.setPipelineVersion(PIPELINE_VERSION);

        DocumentEntity entity = new DocumentEntity();
        entity.setDocumentId(UUID.randomUUID().toString());
        entity.setDocumentName(documentName);
        entity.setOwnerId(null);    // TODO: Implement tenent persistence
        entity.setDocumentDetails(documentDetails);
        entity.setEmbeddingDetails(embeddingDetails);
        entity.setContentHash(data.hashCode());

        return entity;
    }
}
