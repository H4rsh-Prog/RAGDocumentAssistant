package com.h4rsh.ingestion_service.v1.service;

public interface HmacService {
    public String extractTenant(String signature);
}