package com.h4rsh.ingestion_service.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URL;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.service.impl.RetrievalServiceImpl;

public class IngestorImplTests {

    @Test
    void ingestorImplIsAvailable() {
        assertNotNull(RetrievalServiceImpl.class);
    }

    @Test
    void ingestReadsTheRequestedResource() {
        URL resourceUrl = getClass().getResource("/WhiteNights_FiedorMikhailovichDostoievski.epub");
        assertNotNull(resourceUrl);

        IngestionRequest request = new IngestionRequest(resourceUrl.toString());
        EmbeddingModel embeddingModel = mock(EmbeddingModel.class);
        float[] vector = { 1.0f, 0.0f, 0.0f };

        when(embeddingModel.embed(any(Document.class))).thenReturn(vector);
        when(embeddingModel.embed(any(String.class))).thenReturn(vector);
        when(embeddingModel.dimensions()).thenReturn(3);

        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        RetrievalServiceImpl realIngestor = new RetrievalServiceImpl(new TokenTextSplitter(), vectorStore);

        realIngestor.ingest(request);

        List<Document> results = vectorStore.similaritySearch(SearchRequest.builder()
                .query("what was the name of the girl dreamer met?")
                .topK(3)
                .build());

        assertFalse(results.isEmpty());
    }

}
