package com.h4rsh.ingestion_service.v1.dto;

import java.util.List;

import org.springframework.ai.document.Document;

public record RetrievalResponse(
    List<Document> response
) {

}
