package com.h4rsh.ingestion_service.v1.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.h4rsh.ingestion_service.v1.dto.DocumentEntity;
import com.h4rsh.ingestion_service.v1.dto.IngestionRequest;
import com.h4rsh.ingestion_service.v1.service.IngestionService;
import com.h4rsh.ingestion_service.v1.service.handler.DocumentHandler;

@Service
public class IngestionServiceImpl implements IngestionService {
    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;
    private final DocumentHandler documentHandler;

    public IngestionServiceImpl(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore, DocumentHandler documentHandler) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
        this.documentHandler = documentHandler;
    }

    @Override
    public void ingest(IngestionRequest request) {
        try {
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(request.resourceUrl());
            Document document = tikaDocumentReader.get().get(0);
            DocumentEntity entity = documentHandler.processDocument(document, request.resourceName());
            String documentId = entity.getDocumentId();
            int contentHash = entity.getContentHash();

            List<Document> chunks = tokenTextSplitter.apply(List.of(document));
            List<Document> metadataAwareChunks = new ArrayList<>();
            int i = 0;
            for(Document chunk : chunks) {

                Map<String, Object> metadata = new HashMap<String, Object>();
                metadata.put("chunk_index", i);
                metadata.put("document_id", documentId);
                metadata.put("chunk_id", String.format("%d:%d", contentHash, i));
                metadata.put("page_no", null);  // TODO: per Page Citations
                metadata.put("tag", request.optionalTags());

                metadataAwareChunks.add(
                    chunk.mutate()
                        .id(documentId)
                        .metadata(metadata)
                        .build()
                );
            }

            vectorStore.accept(metadataAwareChunks);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Failed to ingest documents into the vector store", exception);
        }
    }
}
