package com.h4rsh.ingestion_service.v1.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.handler.DocumentHandler;
import com.h4rsh.ingestion_service.v1.service.handler.MetadataAwareChunkHandler;

@Service
public class IngestionServiceImpl implements IngestionService {
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;
    private final DocumentHandler documentHandler;
    private final MetadataAwareChunkHandler metadataAwareChunkHandler;

    public IngestionServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore,
            DocumentHandler documentHandler, MetadataAwareChunkHandler chunkHandler) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
        this.documentHandler = documentHandler;
        this.metadataAwareChunkHandler = chunkHandler;
    }

    @Override
    public void ingest(IngestionRequest request, String authHeader) {
        try {
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(request.resourceUrl());
            Document document = tikaDocumentReader.get().get(0);
            String encodedCredentials = authHeader.substring(6).trim();
            String credentials = new String(
                    Base64.getDecoder().decode(encodedCredentials),
                    StandardCharsets.UTF_8);

            int separator = credentials.indexOf(':');
            if (separator < 1) {
                throw new IllegalArgumentException("Invalid Basic credentials");
            }
            String tenantId = credentials.substring(0, separator);

            DocumentEntity entity = documentHandler.processDocument(
                    document,
                    request.resourceName(),
                    tenantId);

            String documentId = entity.getDocumentId();
            int contentHash = entity.getContentHash();

            List<Document> chunks = tokenTextSplitter.apply(List.of(document));
            List<Document> metadataAwareChunks = metadataAwareChunkHandler.fitMetadata(
                    chunks,
                    documentId,
                    contentHash,
                    request.optionalTags());

            vectorStore.accept(metadataAwareChunks);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to ingest documents into the vector store", exception);
        }
    }
}
