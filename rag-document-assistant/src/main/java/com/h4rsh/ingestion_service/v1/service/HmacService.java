package com.h4rsh.ingestion_service.v1.service;

import com.h4rsh.ingestion_service.v1.dto.HmacRequest;

public interface HmacService {
    public void validate(String incomingSignature, HmacRequest request);
    public HmacRequest prepareRequest(String signature);
}