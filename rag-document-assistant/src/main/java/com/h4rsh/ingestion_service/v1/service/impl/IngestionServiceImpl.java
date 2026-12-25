package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.service.IngestionService;

@Service
public class IngestionServiceImpl implements IngestionService {
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;

    public IngestionServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
    }

    @Override
    public void ingest(IngestionRequest ingestionRequestStructure) {
        try {
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(ingestionRequestStructure.resourceUrl());
            List<Document> documents = tikaDocumentReader.get();
            List<Document> chunks = tokenTextSplitter.apply(documents);

            // TODO: CHUNK PRE-PROCESSING BEFORE VECTORIZATION
            
            vectorStore.add(chunks);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to ingest documents into the vector store", exception);
        }
    }
}
