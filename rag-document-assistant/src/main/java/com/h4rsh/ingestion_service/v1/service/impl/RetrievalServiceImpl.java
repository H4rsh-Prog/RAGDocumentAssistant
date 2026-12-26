package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.RetrievalRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalResponse;
import com.h4rsh.ingestion_service.v1.service.RetrievalService;

@Service
public class RetrievalServiceImpl implements RetrievalService {
    private final VectorStore vectorStore;

    public RetrievalServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public RetrievalResponse retrieve(RetrievalRequest retrievalRequest) {
        try {
            List<Document> result = vectorStore.similaritySearch(SearchRequest.builder()
                .query(retrievalRequest.query())
                .topK(retrievalRequest.topK())
                .build());
            return new RetrievalResponse(result);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to retrieve documents from the vector store", exception);
        }
    }
}
