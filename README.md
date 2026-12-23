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

The repository currently contains:

- A Spring Boot application entry point.
- A placeholder `Ingestor` interface and `IngestionRequestStructure` DTO.
- A placeholder `IngestorImpl` that throws `UnsupportedOperationException`.
- Spring AI dependencies for Tika document extraction, Ollama embeddings, and the `VectorStore` abstraction.

The next implementation step is to build a synchronous ingestion stub that proves the complete extraction -> chunking -> embedding -> storage path before adding asynchronous services.

## Intended Architecture

The first version should remain deliberately small:

```text
Document -> TikaDocumentReader -> TextSplitter -> EmbeddingModel -> VectorStore
```

The ingestion flow should preserve the metadata needed for retrieval and citations:

- Document identifier
- Chunk index
- Page or section path
- Tenant identifier
- ACL fields
- Embedding model and version
- Content hash

The planned long-term architecture is a small set of services connected by Kafka:

```text
Client -> API Gateway -> Upload Service
                              |
                              v
                         Kafka event
                              |
                    Parsing / Chunking Worker
                              |
                         Kafka event
                              |
                       Embedding Worker
                              |
                         Kafka event
                              |
                      Indexing Worker -> Vector Store
```

The upload service should own document metadata, ACLs, and processing status. Parsing, chunking, embedding, and indexing should be independently retryable workers. Kafka messages should carry references to stored artifacts rather than entire document payloads.

## Technology Choices

### Current Maven Dependencies

The project uses Spring Boot 4.2.1, Java 17, and Spring AI 1.0.0.

- `spring-ai-tika-document-reader`: extracts text from PDF, DOCX, TXT, HTML, and other formats supported by Apache Tika.
- `spring-ai-starter-model-ollama`: configures a local Ollama `EmbeddingModel`.
- `spring-ai-vector-store`: provides the `VectorStore` abstraction and `SimpleVectorStore`.

### Embedding Model

The recommended starting model is `nomic-embed-text` through Ollama. It is local, deterministic, and avoids per-request API costs.

The embedding model is a schema decision. Changing models requires re-embedding existing chunks and rebuilding the vector index. Persist the model name and dimension with each chunk from the start.

### Vector Store Progression

Do not learn every vector database before writing the ingestion stub. Start with `SimpleVectorStore`, then move to a persistent store when the ingestion logic is proven.

1. **SimpleVectorStore**: zero infrastructure, in-memory, and suitable for a development stub only.
2. **pgvector**: the recommended persistent target. It is PostgreSQL with a vector column and supports SQL-based metadata filtering, migrations, and backups.
3. **Redis with RediSearch**: an alternative if Redis vector search is preferred, but it requires Redis Stack and a separate vector-specific schema.

MySQL is the planned system of record for users, documents, ACLs, and status. A separate PostgreSQL + pgvector database is recommended for the retrieval index because MySQL does not have a first-class Spring AI vector-store integration.

When moving from `SimpleVectorStore` to pgvector, add `spring-ai-starter-vector-store-pgvector`, configure PostgreSQL, and replace the `VectorStore` bean. Ingestion code should continue to depend on the `VectorStore` interface.

## Ingestion Stub Design

The first implementation should be synchronous and focused on correctness:

1. Read a document with `TikaDocumentReader`.
2. Split the extracted text with `TokenTextSplitter` or another sentence-aware splitter.
3. Attach document, page or section, ACL, and embedding-model metadata.
4. Embed the chunks through `EmbeddingModel`.
5. Add the chunks to `SimpleVectorStore`.
6. Verify the stored chunk count and run a known `similaritySearch` query.

A practical starting chunk size is 512-1024 tokens with 10-15% overlap. Structure-aware splitting can be added later for documents with clear headings and sections.

## Access Control

ACL filtering must happen inside the vector query, not after retrieval. A post-filter can expose unauthorized chunks to application logs or the LLM context window.

The authenticated principal should determine the ACL filter on the server. The business database remains the source of truth for permissions, while the vector store receives a server-derived filter expression.

## Build and Run

Prerequisites:

- Java 17
- Maven Wrapper included in `rag-document-assistant`
- Ollama with `nomic-embed-text` available for the planned embedding path

From the repository root:

```powershell
cd rag-document-assistant
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw` instead of `mvnw.cmd`.

The application currently starts as a Spring Boot scaffold. The ingestion implementation is still incomplete.

## Planned Configuration

The planned local embedding configuration is:

```properties
spring.ai.embedding.ollama.options.model=nomic-embed-text
```

When pgvector is added, the vector dimension must match the embedding model. For `nomic-embed-text`, configure:

```properties
spring.ai.vectorstore.pgvector.dimensions=768
spring.ai.vectorstore.pgvector.initialize-schema=true
```

The dimension is baked into the vector table. Changing embedding models later requires recreating the index and re-embedding the existing chunks.

## Roadmap

### MVP

- Implement the synchronous ingestion stub.
- Add chunk and citation metadata.
- Verify extraction, chunking, embedding, and similarity search.
- Introduce `SimpleVectorStore` for local development.

### Persistent Ingestion

- Add pgvector and PostgreSQL.
- Store document metadata, ACLs, processing status, and content hashes.
- Make ingestion idempotent.
- Add explicit re-indexing for embedding-model or chunking changes.

### Production Hardening

- Move slow stages behind Kafka.
- Add per-stage retries and dead-letter queues.
- Add document status tracking and failure diagnostics.
- Add authentication, authorization, and server-derived ACL filters.
- Add metrics, traces, logs, and health checks.

### RAG Features

- Add query and retrieval APIs.
- Add re-ranking.
- Add grounded generation with citations.
- Add caching and evaluation datasets.
- Add multi-tenant isolation and deployment automation.

## Repository Layout

```text
RAGDocumentAssistant/
|-- README.md
`-- rag-document-assistant/
    |-- pom.xml
    `-- src/
        |-- main/
        |   |-- java/
        |   |   |-- com/h4rsh/ingestion_service/
        |   |   `-- v1/
        |   `-- resources/
        `-- test/
```

## Key Implementation Risks

- **Embedding model changes**: vectors are tied to a specific model and dimension.
- **Poor chunking**: retrieval quality depends heavily on chunk boundaries and metadata.
- **ACL leakage**: authorization must be enforced before retrieval reaches the LLM.
- **Duplicate ingestion**: document and stage identity must be idempotent.
- **Lost processing status**: failed documents need a visible and recoverable state.
- **Over-decomposition**: the first version should not introduce separate services until independent scaling or retry boundaries are actually needed.
