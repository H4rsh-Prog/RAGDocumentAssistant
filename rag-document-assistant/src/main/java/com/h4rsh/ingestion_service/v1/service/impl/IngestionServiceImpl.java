package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.handler.ChunkHandler;
import com.h4rsh.ingestion_service.v1.service.handler.DocumentHandler;

@Service
public class IngestionServiceImpl implements IngestionService {
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;
    private final DocumentHandler documentHandler;
    private final ChunkHandler chunkHandler;

    public IngestionServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore,
            DocumentHandler documentHandler, ChunkHandler chunkHandler) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
        this.documentHandler = documentHandler;
        this.chunkHandler = chunkHandler;
    }

    @Override
    public void ingest(IngestionRequest request) {
        try {
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(request.resourceUrl());
            Document document = tikaDocumentReader.get().get(0);
            DocumentEntity entity = documentHandler.processDocument(document, request.resourceName());
            String documentId = entity.getDocumentId();
            int contentHash = entity.getContentHash();

            List<Document> chunks = tokenTextSplitter.apply(List.of(document));
            List<Document> metadataAwareChunks = chunkHandler.fitMetadata(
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
