# RAG Document Assistant

A Java and Spring AI project for building an enterprise document assistant. Users will upload documents, ask natural-language questions, and receive answers grounded in the uploaded content with citations.

The project is currently an early ingestion scaffold. It establishes the Spring Boot application and the Spring AI dependencies needed for document extraction, embedding, and vector storage, but the ingestion pipeline is not implemented yet.

## Project Goals

- Ingest PDF, DOCX, TXT, and HTML documents.
- Split documents into retrievable chunks with citation metadata.
- Generate embeddings with a local or hosted embedding model.
- Store vectors and metadata in a vector store.
- Retrieve only documents and chunks the authenticated user is authorized to access.
- Generate grounded answers with document citations.
- Add observability, retries, and failure handling as the system matures.

## Current Status

This repository currently contains a working local ingestion and retrieval smoke test. It is **not yet a complete RAG application**.

Implemented:

- Spring Boot 4.2.1 application startup.
- Apache Tika document extraction through Spring AI.
- Token-based text splitting with 100-token chunks and 10-token overlap.
- Ollama embeddings using `nomic-embed-text`.
- An in-memory `SimpleVectorStore`.
- Automatic ingestion of the bundled EPUB when the controller is created.
- A `GET /retrieve?q=<query>&k=<topK>` endpoint that returns the closest documents in a response wrapper.
- A Spring context test.

Not implemented yet:

- User-facing document upload or an ingestion API.
- Multiple document or tenant management.
- Persistent vector storage.
- Grounded answer generation or an LLM chat model.
- Citation or source metadata beyond what Spring AI supplies.
- Authentication, authorization, and ACL filtering.
- Retry, failure tracking, observability, or asynchronous processing.

## How the Current Flow Works

```text
Application startup
        |
        v
Controller constructor
        |
        v
IngestorImpl
        |
        v
TikaDocumentReader -> TokenTextSplitter -> SimpleVectorStore
                                                   |
                                                   v
                                         Ollama embeddings

GET /retrieve?q=<query>&k=<topK>
        |
        v
VectorStore.similaritySearch(topK=<topK>)
        |
        v
RetrievalResponse JSON wrapper
```

At startup, `Controller` resolves the bundled EPUB resource and calls `Ingestor.ingest(...)`. `IngestorImpl` reads the EPUB with `TikaDocumentReader`, splits it with `TokenTextSplitter`, and adds the resulting chunks to the vector store. The vector store embeds chunks through Ollama.

The same in-memory vector store is used by the `/retrieve` endpoint. The store is rebuilt whenever the application starts and is lost when the process exits.

## Technology

- Java 17
- Spring Boot 4.2.1
- Spring AI BOM 2.1.1
- Spring Web MVC
- Spring AI Tika document reader
- Spring AI Ollama embedding starter
- Spring AI `VectorStore` and `SimpleVectorStore`
- Maven Wrapper
- JUnit 5 and Mockito

The project uses the Spring AI Ollama embedding model configured in `application-local.properties`:

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.embedding.model=nomic-embed-text
```

## Repository Layout

```text
RAGDocumentAssistant/
|-- README.md
`-- rag-document-assistant/
    |-- pom.xml
    |-- mvnw / mvnw.cmd
    `-- src/
        |-- main/
        |   |-- java/com/h4rsh/ingestion_service/
        |   |   |-- RagDocumentAssistantApplication.java
        |   |   `-- v1/
        |   |       |-- config/Config.java
        |   |       |-- controller/Controller.java
        |   |       |-- dto/
        |   |       `-- service/
        |   |           `-- impl/
        |   `-- resources/
        |       |-- application.properties
        |       |-- application-local.properties
        |       `-- WhiteNights_FiedorMikhailovichDostoievski.epub
        `-- test/java/com/h4rsh/ingestion_service/
```

## Prerequisites

- Java 17
- Ollama running at `http://localhost:11434`
- The `nomic-embed-text` model available in Ollama

Install or pull the model with your Ollama installation, for example:

```powershell
ollama pull nomic-embed-text
```

No API key is required because the application uses a local Ollama endpoint.

## Build and Run

From the repository root:

```powershell
cd rag-document-assistant
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw` instead of `mvnw.cmd`.

The application starts on the default Spring Boot port, `8080`, unless overridden.

Because `application.properties` activates the `local` profile, the Ollama settings in `application-local.properties` are used automatically.

## Query the Application

After startup has completed ingestion, query the vector store with:

```powershell
curl "http://localhost:8080/retrieve?q=what%20was%20the%20name%20of%20the%20girl%20dreamer%20met&k=3"
```

The `k` parameter is optional and defaults to `3`. The endpoint returns a `RetrievalResponse` JSON object with a `response` array containing the matching `Document` objects. Each document includes the text and metadata supplied by Spring AI.

The retrieval endpoint is a smoke test, not a conversational RAG endpoint. It does not generate an answer or cite a source.

## Tests

The test suite currently has one test class:

- `RagDocumentAssistantApplicationTests`: verifies that the Spring application context loads.

Run all tests with:

```powershell
cd rag-document-assistant
.\mvnw.cmd test
```

The application context test uses the configured Ollama embedding model bean and may require Ollama to be available when the Spring context starts.

## Configuration Notes

- `spring.application.name` is `rag-document-assistant`.
- The `local` profile is active by default.
- `TokenTextSplitter` uses a chunk size of 100 and overlap of 10.
- `SimpleVectorStore` is created from the configured `EmbeddingModel`.
- The application ingests the EPUB in the controller constructor, so startup is coupled to ingestion and Ollama availability.
- The controller currently assumes that the bundled EPUB resource exists and does not handle missing resources or ingestion failures.

## Current Limitations

- **In-memory storage:** all vectors disappear when the application stops.
- **Startup ingestion:** the application cannot serve `/retrieve` until the controller constructor has ingested the document.
- **Single fixed document:** the EPUB path is hard-coded in the controller.
- **No upload path:** callers cannot supply their own documents.
- **No answer generation:** `/retrieve` returns retrieved chunks only.
- **No metadata contract:** ingestion does not add document ID, chunk index, tenant, ACL, model version, or content hash metadata.
- **No persistence or idempotency:** restarting rebuilds the store and re-ingests the document.
- **No security:** the endpoint has no authentication or authorization.
- **No error handling:** ingestion failures are not translated into a documented API or recoverable state.

## Suggested Next Steps

1. Make ingestion explicit through a service or API instead of running it in the controller constructor.
2. Add a document ID, chunk index, source, embedding model, and content hash to chunk metadata.
3. Add a real query response model and a grounded answer endpoint.
4. Replace `SimpleVectorStore` with a persistent vector store such as pgvector.
5. Add upload support, document status, idempotency, and re-indexing.
6. Add authentication, server-side ACL filtering, tests for authorization, and production observability.
