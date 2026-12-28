package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.DocumentEntity;
import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.handler.DocumentHandler;

@Service
public class IngestionServiceImpl implements IngestionService {
    private final VectorStore vectorStore;
    private final DocumentHandler documentHandler;

    public IngestionServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore, DocumentHandler documentHandler) {
        this.vectorStore = vectorStore;
        this.documentHandler = documentHandler;
    }

    @Override
    public void ingest(IngestionRequest ingestionRequestStructure) {
        try {
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(ingestionRequestStructure.resourceUrl());
            Document document = tikaDocumentReader.get().get(0);
            DocumentEntity entity = documentHandler.processDocument(document);
            String documentId = entity.getDocumentId();
            int contentHash = entity.getContentHash();

            // TODO: CHUNK PRE-PROCESSING BEFORE VECTORIZATION
            
            vectorStore.accept(List.of(document));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to ingest documents into the vector store", exception);
        }
    }
}
