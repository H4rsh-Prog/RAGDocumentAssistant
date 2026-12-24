package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.List;
import java.util.logging.Logger;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.IngestionRequestStructure;
import com.h4rsh.ingestion_service.v1.service.Ingestor;

@Service
public class IngestorImpl implements Ingestor {
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;


    private Logger log = Logger.getLogger("IngestorImpl");

    public IngestorImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
    }

    @Override
    public void ingest(IngestionRequestStructure ingestionRequestStructure) {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(ingestionRequestStructure.resourceUrl());
        List<Document> documents = tikaDocumentReader.get();
        List<Document> chunks = tokenTextSplitter.apply(documents);
        
        vectorStore.add(chunks);
        log.info("finished ingestion");
    }

    public List<Document> smokeRunQuery(String query){
        List<Document> results = vectorStore.similaritySearch(SearchRequest.builder()
            .query(query)
            .topK(3)
            .build());

        results.forEach(d ->
            log.info(String.valueOf(d)) 
        );
        
        log.info("finished smoke run");
        return results;
    }

}
