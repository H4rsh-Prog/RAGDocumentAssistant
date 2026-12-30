# RAG Document Assistant

A Spring Boot and Spring AI service for ingesting documents into an in-memory vector store and retrieving the most relevant chunks for a query.

The project is a local retrieval prototype. It currently exposes HTTP APIs for ingestion and similarity search, but it does not yet generate grounded answers or provide authentication, persistence, or citation-aware response formatting.

## Current State

Implemented:

- Spring Boot 4.2.1 application startup.
- `POST /ingest` for ingesting a document from a resource URL.
- Apache Tika document extraction through Spring AI.
- Token-based splitting with 300-token chunks and 40-token overlap.
- Chunk metadata for document ID, content hash, chunk index, chunk ID, page placeholder, and optional tags.
- Ollama embeddings using `nomic-embed-text`.
- An in-memory `SimpleVectorStore`.
- `GET /retrieve?q=<query>&k=<topK>` for similarity search.
- JPA entities and repositories for documents and tenants, plus MySQL datasource configuration.
- A Spring context test.

Not implemented or not connected end to end:

- File upload or multipart ingestion.
- Persistent vector storage.
- Saving the transient document entity through `DocumentRepository`.
- Tenant assignment and persistence; `DocumentHandler` currently leaves the owner as `null`.
- Document status, idempotency, and re-indexing.
- Tenant access-control filtering.
- Grounded answer generation or a chat model.
- Citation-aware response formatting.
- Authentication, authorization, and production observability.

## How the Current Flow Works

```text
POST /ingest
    |
    v
IngestionServiceImpl
    |
    v
TikaDocumentReader -> DocumentHandler -> TokenTextSplitter
                                            |
                                            v
                                  ChunkHandler adds metadata
                                            |
                                            v
                              SimpleVectorStore (Ollama embeddings)

GET /retrieve?q=<query>&k=<topK>
    |
    v
RetrievalServiceImpl
    |
    v
VectorStore.similaritySearch(topK=<topK>)
    |
    v
RetrievalResponse { "response": [...] }
```

`IngestionServiceImpl` reads the supplied resource URL with `TikaDocumentReader`, creates a transient document entity, splits the document, attaches metadata to each chunk, and adds the chunks to the vector store. `DocumentHandler` generates a UUID document ID and a Java `hashCode()`-based content hash. `ChunkHandler` assigns chunk IDs and indexes.

The document entity is not currently saved through `DocumentRepository`, and the tenant owner is not assigned. JPA/MySQL configuration is therefore present for upcoming persistence work, but it is not required for the current vector ingestion/retrieval flow.

The vector store is in memory and is recreated when the application starts. Ingested documents are lost when the process exits.

## Technology

- Java 17
- Spring Boot 4.2.1
- Spring AI BOM 2.1.1
- Spring Web MVC
- Spring AI Tika document reader
- Spring AI Ollama embedding starter
- Spring AI `VectorStore` and `SimpleVectorStore`
- Spring Data JPA and MySQL Connector/J
- Maven Wrapper
- JUnit 5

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
        |   |           |-- handler/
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
- A MySQL instance at `localhost:3301` only when exercising JPA/persistence configuration

Pull the embedding model with:

```powershell
ollama pull nomic-embed-text
```

No API key is required because the application uses the local Ollama endpoint.

## Build and Run

From the repository root:

```powershell
cd rag-document-assistant
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw` instead of `mvnw.cmd`.

The application uses port `8080` by default. `application.properties` activates the `local` profile, and `application-local.properties` supplies the Ollama connection, embedding model, and MySQL datasource settings.

The datasource is configured for `rda_schema` at `jdbc:mysql://localhost:3301/rda_schema`. The current ingestion and retrieval path does not use `DocumentRepository` or `TenantRepository`, so it can still be exercised without persisting documents.

## API

### Ingest a Document

`POST /ingest` accepts JSON with a resource URL, a display name, and optional tags:

```json
{
  "resourceUrl": "file:///C:/path/to/document.pdf",
  "resourceName": "document.pdf",
  "optionalTags": ["reference", "internal"]
}
```

Example request:

```powershell
curl -X POST "http://localhost:8080/ingest" `
  -H "Content-Type: application/json" `
  -d '{"resourceUrl":"file:///C:/path/to/document.pdf","resourceName":"document.pdf","optionalTags":["reference"]}'
```

The endpoint currently returns no response body. Ingestion failures are translated to `IllegalStateException` with a generic failure message.

The `resourceUrl` must be a URL understood by Spring AI's `TikaDocumentReader`. The bundled EPUB is available in `src/main/resources`, but it is no longer automatically ingested at startup.

### Retrieve Similar Chunks

```powershell
curl "http://localhost:8080/retrieve?q=what%20was%20the%20girl%20dreamer%20met&k=3"
```

- `q` is required.
- `k` is optional and defaults to `3`.
- The response is a `RetrievalResponse` object with a `response` array.

Example response shape:

```json
{
  "response": [
    {
      "id": "1234567890:0",
      "text": "Retrieved chunk text",
      "metadata": {
        "document_id": "...",
        "chunk_index": 0,
        "chunk_id": "1234567890:0",
        "page_no": null,
        "tag": ["reference"]
      }
    }
  ]
}
```

The exact JSON representation of Spring AI `Document` objects is controlled by the Spring AI library. `/retrieve` returns chunks only; it does not generate an answer.

## Configuration

`application.properties`:

```properties
spring.application.name=rag-document-assistant
spring.profiles.active=local
pipeline.version=alpha-v4
```

`application-local.properties`:

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.embedding.model=nomic-embed-text
spring.datasource.url=jdbc:mysql://localhost:3301/rda_schema?allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=rda_user
spring.datasource.password=<configured-local-password>
```

The token splitter is configured in `Config` with a chunk size of 300 and overlap of 40.

## Tests

The test suite currently has one test class:

- `RagDocumentAssistantApplicationTests`: verifies that the Spring application context loads.

The test suite has no focused controller, service, repository, chunking, or retrieval tests yet.

Run all tests with:

```powershell
cd rag-document-assistant
.\mvnw.cmd test
```

The context test creates the configured Ollama embedding model bean and may require Ollama to be available when the Spring context starts.

## Current Limitations

- **In-memory storage:** all vectors disappear when the application stops.
- **No automatic ingestion:** callers must explicitly invoke `POST /ingest`.
- **No file upload:** ingestion accepts a resource URL rather than uploaded bytes.
- **No persistence or idempotency:** JPA repositories exist, but ingestion does not save documents; repeated ingestion can create duplicate chunks.
- **No answer generation:** `/retrieve` returns retrieved chunks only.
- **Incomplete metadata:** page numbers are placeholders, and document owner/ACL details are not implemented.
- **No security:** the endpoints have no authentication or authorization.
- **No production error contract:** failures are not mapped to documented HTTP error responses.
- **Limited test coverage:** the only test checks that the application context loads.

## Suggested Next Steps

1. Persist document and tenant entities, assign a tenant owner, and connect repository operations to ingestion.
2. Add multipart file upload and validate supported document types and size limits.
3. Add document status, idempotency, re-indexing, and persistent vector storage.
4. Add source, page, model, pipeline version, and content hash metadata to the retrieval contract.
5. Add a grounded answer endpoint with citations.
6. Add authentication, tenant isolation, and server-side ACL filtering.
7. Add focused service/controller tests, retries, observability, and production error handling.
