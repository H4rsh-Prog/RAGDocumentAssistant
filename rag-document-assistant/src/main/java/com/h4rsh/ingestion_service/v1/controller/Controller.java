package com.h4rsh.ingestion_service.v1.controller;

import java.net.URL;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequestStructure;
import com.h4rsh.ingestion_service.v1.service.Ingestor;

@RestController
public class Controller {
    private final VectorStore vectorStore;
    
    public Controller(Ingestor ingestor, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        
        URL resourceUrl = getClass().getResource("/WhiteNights_FiedorMikhailovichDostoievski.epub");
        ingestor.ingest(new IngestionRequestStructure(resourceUrl.toString()));
    }

    @GetMapping("/q")
    public List<Document> smokeTest(@RequestParam("q") String query) {
        List<Document> results = vectorStore.similaritySearch(SearchRequest.builder()
            .query(query)
            .topK(3)
            .build());
        
        return results;
    }
    
}
