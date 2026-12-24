package com.h4rsh.ingestion_service.v1.controller;

import java.net.URL;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequestStructure;
import com.h4rsh.ingestion_service.v1.service.Ingestor;

@RestController
public class Controller {
    private final Ingestor ingestor;
    
    public Controller(Ingestor ingestor) {
        this.ingestor = ingestor;
    }

    @GetMapping("/test")
    public String smokeTest() {
        URL resourceUrl = getClass().getResource("/WhiteNights_FiedorMikhailovichDostoievski.epub");
        ingestor.ingest(new IngestionRequestStructure(resourceUrl.toString()));
        return "test finished";
    }
    
}
