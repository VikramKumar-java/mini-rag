# Mini RAG Application

A document-based Retrieval-Augmented Generation (RAG) application built with **Java, Spring Boot, Spring AI, Ollama, and MariaDB Vector Store**.

The application retrieves relevant information from stored documents and provides that context to an LLM to generate grounded answers. The prompt instructs the model to answer only from the retrieved context and to avoid inventing information.

## Features

- Load source text documents into the application.
- Split documents into smaller chunks using Spring AI `TokenTextSplitter`.
- Generate embeddings through the configured Ollama embedding model.
- Store document vectors in MariaDB Vector Store.
- Perform similarity search using a query, returning up to 3 matching chunks with a similarity threshold of `0.5`.
- Generate context-aware answers using an Ollama chat model.
- Return a fixed fallback response when retrieval returns no usable context.
- Expose REST endpoints for ingestion, document search, and RAG question answering.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application language |
| Spring Boot 4.2.0 | Application framework |
| Spring AI 2.1.0 | LLM, embedding, document and vector-store integration |
| Ollama | Local chat and embedding model runtime |
| `codellama:7b` | Configured chat model |
| `nomic-embed-text` | Configured embedding model |
| MariaDB | Relational database and vector storage |
| Docker Compose | MariaDB container setup |
| Maven | Dependency and build management |

## Architecture

### High-level component architecture

```mermaid
flowchart TB
    Client[REST Client]
    subgraph App[Spring Boot Mini RAG Application]
        C1[DocumentController<br/>POST /api/load]
        C2[DocumentRetrievalController<br/>POST /api/search]
        C3[RagController<br/>GET /api/rag/ask]

        Ingest[DocumentIngestionService]
        Helper[Helper<br/>Sample source text]
        Splitter[TokenTextSplitter]
        Retrieval[DocumentRetrievalService]
        Rag[RagService]
        Prompts[system.st and user.st]
        ChatClient[Spring AI ChatClient]
        VectorStore[Spring AI VectorStore]
    end

    DB[(MariaDB Vector Store)]
    Ollama[Ollama Runtime<br/>Chat + Embedding Models]

    Client --> C1
    C1 --> Ingest
    Ingest --> Helper
    Ingest --> Splitter
    Splitter --> VectorStore
    VectorStore --> DB
    VectorStore -. embedding generation .-> Ollama

    Client --> C2
    C2 --> Retrieval
    Retrieval --> VectorStore
    VectorStore --> DB

    Client --> C3
    C3 --> Rag
    Rag --> Retrieval
    Retrieval --> VectorStore
    Rag --> Prompts
    Rag --> ChatClient
    ChatClient --> Ollama
    Rag --> C3
    C3 --> Client
```

### Document ingestion flow

```mermaid
flowchart TD
    A[POST /api/load] --> B[DocumentController]
    B --> C[DocumentIngestionService]
    C --> D[Helper.getDocuments]
    D --> E[Create Spring AI Documents]
    E --> F[TokenTextSplitter]
    F --> G[Split into chunks]
    G --> H[VectorStore.add]
    H --> I[Embedding model via Ollama]
    I --> J[(MariaDB Vector Store)]
    J --> K[Return number of chunks]
```

1. The client calls `POST /api/load`.
2. `DocumentController` invokes `DocumentIngestionService`.
3. `Helper` supplies the sample Java and Spring-related text entries and converts them into Spring AI `Document` objects.
4. `TokenTextSplitter` splits the documents into chunks.
5. `VectorStore.add()` sends the chunks to the configured vector store. The embedding integration creates vector representations using the configured Ollama embedding model.
6. The MariaDB Vector Store persists the vectors and document content.

### Question answering flow

```mermaid
flowchart TD
    A[GET /api/rag/ask?query=...] --> B[RagController]
    B --> C[RagService.generateAnswer]
    C --> D[DocumentRetrievalService.retrieveDocuments]
    D --> E[Build SearchRequest]
    E --> F[VectorStore.similaritySearch]
    F --> G[(MariaDB Vector Store)]
    G --> H[Top 3 relevant documents<br/>similarity threshold 0.5]
    H --> I[Combine retrieved text as context]
    I --> J{Context available?}
    J -- No --> K[Return fallback message]
    J -- Yes --> L[Load system.st and user.st]
    L --> M[Build context + question prompt]
    M --> N[Spring AI ChatClient]
    N --> O[Ollama chat model]
    O --> P[Return generated answer]
```

The retrieval service uses the following search settings in the current source code:

- `topK(3)`: request up to three relevant documents.
- `similarityThreshold(0.5)`: apply the configured similarity threshold.
- `VectorStore.similaritySearch(...)`: perform semantic similarity retrieval.

`RagService` then combines the retrieved text into the prompt context and sends the prompt to the configured chat model through `ChatClient`.

## Project Structure

```text
mini-rag/
├── compose.yaml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/minirag/mini_rag/
    │   │   ├── MiniRagApplication.java
    │   │   ├── config/
    │   │   │   └── AiConfig.java
    │   │   ├── controller/
    │   │   │   ├── DocumentController.java
    │   │   │   ├── DocumentRetrievalController.java
    │   │   │   └── RagController.java
    │   │   ├── dto/
    │   │   │   └── SearchRequestDto.java
    │   │   ├── helper/
    │   │   │   └── Helper.java
    │   │   └── service/
    │   │       ├── DocumentIngestionService.java
    │   │       ├── DocumentRetrievalService.java
    │   │       └── RagService.java
    │   └── resources/
    │       ├── application.properties
    │       └── prompts/
    │           ├── system.st
    │           └── user.st
    └── test/
        └── java/com/minirag/mini_rag/
            └── MiniRagApplicationTests.java
```

## Prerequisites

Install or configure:

- JDK 25
- Maven (or use the included Maven Wrapper)
- Docker Desktop / Docker Engine with Docker Compose
- Ollama

## Setup and Run

### 1. Clone the repository

```bash
git clone https://github.com/VikramKumar-java/mini-rag.git
cd mini-rag
```

### 2. Start MariaDB

The repository includes a `compose.yaml` file.

```bash
docker compose up -d
```

**Important configuration check:** the current Compose file publishes MariaDB host port `3309` to container port `3306`, while the checked-in `application.properties` points to host port `3308`. These values must match before running the application. Either change the Compose mapping to `"3308:3306"` or change the JDBC URL to use port `3309`.

Also configure a secure local database password and make the same password available to Spring Boot. Do not commit real passwords or credentials to GitHub.

### 3. Start Ollama and pull the configured models

Make sure the Ollama service is running, then run:

```bash
ollama pull codellama:7b
ollama pull nomic-embed-text
```

The application properties configure Ollama at:

```properties
spring.ai.ollama.base-url=http://localhost:11434
```

### 4. Configure the database connection

Update `src/main/resources/application.properties` for your local MariaDB instance. For example:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3308/mini_rag
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver
```

Set the `DB_PASSWORD` environment variable to your local database password. Ensure the port matches the Compose mapping.

The project configures MariaDB Vector Store initialization and cosine distance:

```properties
spring.ai.vectorstore.mariadb.initialize-schema=true
spring.ai.vectorstore.mariadb.distance-type=COSINE
```

### 5. Run the Spring Boot application

Using Maven Wrapper:

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Or run `MiniRagApplication.java` from your IDE.

The application uses Spring Boot's configured default HTTP port (8080 unless overridden).

## REST API Endpoints

### 1. Load documents

**Endpoint**

```http
POST /api/load
```

**Example**

```bash
curl -X POST http://localhost:8080/api/load
```

This loads the sample text entries from `Helper`, splits them into chunks and stores them in the vector store.

**Response shape**

```json
{
  "message": "Documents loaded successfully",
  "totalChunks": 20
}
```

`totalChunks` is calculated at runtime; the value above is an illustrative example and may differ depending on the splitter configuration.

### 2. Search relevant documents

**Endpoint**

```http
POST /api/search
Content-Type: application/json
```

**Request**

```json
{
  "query": "What is the JVM?"
}
```

**Example**

```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d "{\"query\":\"What is the JVM?\"}"
```

Returns the text of the matching documents joined with newline characters.

### 3. Ask a question using RAG

**Endpoint**

```http
GET /api/rag/ask?query=What%20is%20the%20JVM
```

**Example**

```bash
curl "http://localhost:8080/api/rag/ask?query=What%20is%20the%20JVM"
```

The endpoint retrieves relevant context and passes it with the question to the Ollama chat model. If no context is retrieved, the service returns:

```text
I dont have enough information in the provided documents
```

## Prompt Design

The prompt templates are stored under `src/main/resources/prompts/`.

- **`system.st`** defines the assistant's role and rules: use only the supplied context, do not invent information, and keep answers concise.
- **`user.st`** supplies the retrieved `{context}` and the user's `{query}` to the model.

This prompt design is intended to keep responses grounded in the retrieved documents. It does not, by itself, guarantee that a language model will never produce an unsupported statement.

## Current Implementation Scope

The architecture and diagrams above describe the source code currently present in this repository.

Implemented in the checked-in source:

- Sample in-memory text source in `Helper`.
- Spring AI document creation and token-based splitting.
- Embedding/vector storage integration through `VectorStore` and MariaDB.
- Similarity-based retrieval.
- Prompt-based context augmentation in `RagService`.
- LLM response generation through Spring AI `ChatClient` and Ollama.

Not present in the inspected source code:

- File upload or PDF ingestion.
- External document parsing pipeline.
- Query rewriting or multi-query expansion.
- `RetrievalAugmentationAdvisor` configuration.
- A separate reranking, filtering, or context-compression post-retrieval stage.
- Hugging Face model integration.

The current implementation is a straightforward RAG pipeline: **ingest → split → embed/store → retrieve → build prompt context → generate answer**. The README intentionally does not describe advanced RAG features as implemented because they are not present in the inspected source files.

## Future Enhancements

Possible next steps (not currently implemented):

- Support PDF and other file formats for ingestion.
- Add metadata filtering and document-level source tracking.
- Add query transformation and multi-query retrieval.
- Add reranking and context compression.
- Add source references to generated answers.
- Add API validation, exception handling and integration tests.

## Author

**Vikram Kumar Sangishetti**

- GitHub: [VikramKumar-java](https://github.com/VikramKumar-java)
- Repository: [mini-rag](https://github.com/VikramKumar-java/mini-rag)
