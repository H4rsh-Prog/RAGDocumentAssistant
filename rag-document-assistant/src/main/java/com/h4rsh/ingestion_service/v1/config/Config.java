package com.h4rsh.ingestion_service.v1.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
public class Config {

    @Bean
    TokenTextSplitter tokenTextSplitter() {
        return TokenTextSplitter.builder()
        .withChunkSize(100)
        .withChunkOverlap(10)
        .withKeepSeparator(true)
        .build();
    }

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
    
    @Bean
	@Primary
	RestClient.Builder restClientBuilder() {
		return RestClient.builder();
	}

    @Bean
    RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }
}
