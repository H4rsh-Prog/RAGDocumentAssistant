# RAG Document Assistant

A Spring Boot and Spring AI service for ingesting documents into an in-memory vector store and retrieving the most relevant chunks for a query.

The project is a local retrieval prototype. It exposes versioned HTTP APIs for ingestion and similarity search, persists document metadata for existing tenants in MySQL, and includes an experimental HMAC authentication filter. It does not yet provide grounded answer generation, persistent vector storage, or citation-aware responses.

## Current State

Implemented:

- Spring Boot 4.2.1 application startup.
- `POST /v1/ingest` for ingesting a document from a resource URL.
- Apache Tika document extraction through Spring AI.
- Token-based splitting with 300-token chunks and 40-token overlap.
- Ollama embeddings using `nomic-embed-text`.
- An in-memory `SimpleVectorStore`.
- `GET /v1/retrieve?q=<query>&k=<topK>` for similarity search.
- JPA entities and repositories for documents and tenants, with MySQL datasource configuration.
- Document metadata persistence, including tenant owner, embedding model, pipeline version, file size, and content hash.
- Spring Security with custom HMAC-related filters and a stateless filter chain.
- A Spring context test.

Not implemented or not connected end to end:

- File upload or multipart ingestion.
- Persistent vector storage.
- Document status, idempotency, and re-indexing.
- Tenant ACL filtering during retrieval.
- Reliable chunk metadata: `chunk_index` and chunk IDs are not incremented in the current `MetadataAwareChunkHandler` loop.
- Grounded answer generation or a chat model.
- Citation-aware response formatting.
- Production-ready authentication and observability.

## How the Current Flow Works

```text
POST /v1/ingest
    |
    v
Security filters -> IngestionServiceImpl
    |
    v
TikaDocumentReader -> DocumentHandler -> TokenTextSplitter
                            |                   |
                            v                   v
                    MySQL document row    Chunk metadata
                                            |
                                            v
                              SimpleVectorStore (Ollama embeddings)

GET /v1/retrieve?q=<query>&k=<topK>
    |
    v
Security filters -> RetrievalServiceImpl
    |
    v
VectorStore.similaritySearch(topK=<topK>)
    |
    v
RetrievalResponse { "response": [...] }
```

`IngestionServiceImpl` reads the supplied resource URL with `TikaDocumentReader`, extracts Basic credentials from the `Authorization` header, and uses the tenant ID as the key for tenant lookup. `DocumentHandler` looks up the existing tenant, creates the document entity, saves it through `DocumentRepository`, and returns metadata used for chunk construction. The document is split, metadata is attached, and chunks are added to the vector store.

The vector store is in memory and recreated when the application starts. Ingested vectors are lost when the process exits, even though document metadata may remain in MySQL.

## Technology

- Java 17
- Spring Boot 4.2.1
- Spring AI BOM 2.1.1
- Spring Web MVC
- Spring AI Tika document reader
- Spring AI Ollama embedding starter
- Spring AI `VectorStore` and `SimpleVectorStore`
- Spring Data JPA and MySQL Connector/J
- Spring Security with custom HMAC-related filters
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
- A MySQL instance at `localhost:3301` for ingestion because `DocumentHandler` looks up and saves tenant/document records
- A tenant row in the configured database matching the tenant ID supplied in Basic credentials
- An `hmac.secret` value for constructing the `HmacService` bean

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

The datasource is configured for `rda_schema` at `jdbc:mysql://localhost:3301/rda_schema`. Ingestion requires an existing tenant and saves document metadata through JPA.

Set `hmac.secret` externally, for example:

```powershell
$env:HMAC_SECRET="replace-with-a-local-secret"
.\mvnw.cmd spring-boot:run
```

Spring property binding maps `HMAC_SECRET` to `hmac.secret`.

## API

### Ingest a Document

`POST /v1/ingest` accepts JSON with a resource URL, a display name, and optional tags:

```json
{
  "resourceUrl": "file:///C:/path/to/document.pdf",
  "resourceName": "document.pdf",
  "optionalTags": ["reference", "internal"]
}
```

The endpoint requires `Authorization` and `Hmac-Signature` headers. The custom filters are experimental: `HmacValidationFilter` and `HmacAuthenticationFilter` parse the authorization value and request body, and `HmacServiceImpl` validates an HMAC-SHA256 signature.

The endpoint currently returns no response body. Ingestion failures are translated to `IllegalStateException` with a generic failure message.

The `resourceUrl` must be a URL understood by Spring AI's `TikaDocumentReader`. The bundled EPUB is available in `src/main/resources`, but it is no longer automatically ingested at startup.

### Retrieve Similar Chunks

```text
GET /v1/retrieve?q=<query>&k=<topK>
```

- `q` is required.
- `k` is optional and defaults to `3`.
- The response is a `RetrievalResponse` object with a `response` array.
- The same security filter chain applies to retrieval requests.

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

The exact JSON representation of Spring AI `Document` objects is controlled by the Spring AI library. `/v1/retrieve` returns chunks only; it does not generate an answer.

## Configuration

`application.properties`:

```properties
spring.application.name=rag-document-assistant
spring.profiles.active=local
pipeline.version=alpha-v5
```

`application-local.properties`:

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.embedding.model=nomic-embed-text
spring.datasource.url=jdbc:mysql://localhost:3301/rda_schema?allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=rda_user
spring.datasource.password=<configured-local-password>
```

`hmac.secret` is not present in the checked-in properties and must be supplied externally.

The token splitter is configured in `Config` with a chunk size of 300 and overlap of 40.

## Tests

The test suite currently has one test class:

- `RagDocumentAssistantApplicationTests`: verifies that the Spring application context loads.

The test suite has no focused controller, service, repository, security, chunking, or retrieval tests yet.

Run all tests with:

```powershell
cd rag-document-assistant
.\mvnw.cmd test
```

The context test loads the application configuration and may require `hmac.secret`, Ollama, and MySQL connectivity depending on bean initialization and datasource behavior.

## Current Limitations

- **In-memory vectors:** all vectors disappear when the application stops.
- **No automatic ingestion:** callers must explicitly invoke `POST /v1/ingest`.
- **No file upload:** ingestion accepts a resource URL rather than uploaded bytes.
- **No idempotency:** repeated ingestion can create duplicate document records and chunks.
- **Incomplete chunk metadata:** the loop does not increment `chunk_index` or the numeric component of chunk IDs.
- **No retrieval ACL filtering:** tenant and document ownership are not used to filter vector search results.
- **No answer generation:** `/v1/retrieve` returns retrieved chunks only.
- **Incomplete citations:** page numbers remain placeholders.
- **Experimental security:** HMAC handling is incomplete and may fail on malformed or missing headers and empty GET bodies.
- **No production error contract:** failures are not mapped to documented HTTP error responses.
- **Limited test coverage:** the only test checks that the application context loads.

## Suggested Next Steps

1. Complete HMAC validation and document the exact canonical request/signature format.
2. Fix chunk metadata indexing and add page-aware document parsing.
3. Add tenant-scoped vector filtering and enforce tenant isolation during retrieval.
4. Add multipart file upload and validate supported document types and size limits.
5. Add document status, idempotency, re-indexing, and persistent vector storage.
6. Add a grounded answer endpoint with citations.
7. Add focused controller, service, repository, security, chunking, and retrieval tests.
8. Add retries, observability, and production error handling.
