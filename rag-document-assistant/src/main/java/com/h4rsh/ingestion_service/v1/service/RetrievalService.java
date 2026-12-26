package com.h4rsh.ingestion_service.v1.service;

import com.h4rsh.ingestion_service.v1.dto.RetrievalRequest;
import com.h4rsh.ingestion_service.v1.dto.RetrievalResponse;

public interface RetrievalService {
    public RetrievalResponse retrieve(RetrievalRequest retrievalRequest);
}
