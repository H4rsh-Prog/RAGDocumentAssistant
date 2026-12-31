package com.h4rsh.ingestion_service.v1.service.handler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

@Service
public class MetadataAwareChunkHandler {
    public List<Document> fitMetadata(List<Document> chunks, String documentId, int contentHash, List<String> optionalTags){
        List<Document> metadataAwareChunks = new ArrayList<>();
        int i = 0;
        for(Document chunk : chunks) {
            Map<String, Object> metadata = new HashMap<String, Object>();
            metadata.put("chunk_index", i);
            metadata.put("document_id", documentId);
            metadata.put("chunk_id", String.format("%d:%d", contentHash, i));
            metadata.put("page_no", null);  // TODO: per Page Citations
            metadata.put("tag", optionalTags);

            metadataAwareChunks.add(
                chunk.mutate()
                    .id(String.format("%d:%d", contentHash, i))
                    .metadata(metadata)
                    .build()
            );
        }
        return metadataAwareChunks;
    }
}
