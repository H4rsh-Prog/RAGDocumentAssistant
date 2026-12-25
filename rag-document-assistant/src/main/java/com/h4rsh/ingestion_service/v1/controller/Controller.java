package com.h4rsh.ingestion_service.v1.controller;

import java.net.URL;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalResponse;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.RetrievalService;

@RestController
public class Controller {
    private final RetrievalService retrievalService;

    public Controller(IngestionService ingestor, RetrievalService retrievalService) {
        this.retrievalService = retrievalService;

        URL resourceUrl = getClass().getResource("/WhiteNights_FiedorMikhailovichDostoievski.epub");
        ingestor.ingest(new IngestionRequest(resourceUrl.toString()));
    }

    @GetMapping("/retrieve")
    public RetrievalResponse retrieve(@RequestParam("q") String query, @RequestParam(name = "k", required = false, defaultValue = "3") int topK) {
        return retrievalService.retrieve(new RetrievalRequest(query, topK));
    }
    
}
