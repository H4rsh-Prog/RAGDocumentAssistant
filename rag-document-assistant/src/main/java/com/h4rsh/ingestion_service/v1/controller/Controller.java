package com.h4rsh.ingestion_service.v1.controller;

import org.springframework.messaging.handler.annotation.Header;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalResponse;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.RetrievalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class Controller {
    private final IngestionService ingestionService;
    private final RetrievalService retrievalService;

    public Controller(IngestionService ingestionService, RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
        this.ingestionService = ingestionService;
    }

    @PostMapping("ingest")
    public void postMethodName(@RequestBody IngestionRequest ingestionRequest,
            @Header(name = "HMAC-SIGNATURE") String signature) {
        ingestionService.ingest(ingestionRequest, signature);
    }

    @GetMapping("/retrieve")
    public RetrievalResponse retrieve(@RequestParam("q") String query,
            @RequestParam(name = "k", required = false, defaultValue = "3") int topK) {
        return retrievalService.retrieve(new RetrievalRequest(query, topK));
    }

}
