# HR AI Project — Employee Management + RAG Chatbot

A Spring Boot backend that demonstrates the exact skill set employers like peopleHum
look for: Java, Spring Boot, REST APIs, JPA/MySQL, clean layered architecture, and
an **AI-powered RAG (Retrieval-Augmented Generation) chatbot** built with **Spring AI**.

## What this project demonstrates

| JD Skill | Where it lives in this project |
|---|---|
| Java + OOP | Entity/DTO/Service classes throughout |
| Spring Boot + REST APIs | `EmployeeController`, `ChatController` |
| Request-response flow, error handling, logging | `GlobalExceptionHandler`, SLF4J logging in services |
| SQL / MySQL | `EmployeeRepository` (Spring Data JPA) |
| Clean code / layered architecture | Controller → Service → Repository separation |
| Microservices readiness | Stateless REST service, externalized config |
| AI/LLM, RAG pipelines | `RagService`, `AiConfig` |
| Vector databases / embeddings | `VectorStore` (Spring AI abstraction) |

## Tech Stack

- Java 17, Spring Boot 3.3.x
- Spring Web, Spring Data JPA, Bean Validation
- MySQL / MariaDB
- Spring AI (OpenAI-compatible chat + embedding models, in-memory vector store)
- Lombok, JUnit 5, Mockito

## Project Structure

```
src/main/java/com/peoplehum/hrai/
├── HrAiApplication.java          # main entry point
├── controller/
│   ├── EmployeeController.java   # CRUD REST API
│   └── ChatController.java       # RAG chatbot endpoints
├── service/
│   ├── EmployeeService.java      # business logic for employees
│   └── RagService.java           # ingestion + retrieval + LLM call
├── repository/
│   └── EmployeeRepository.java   # Spring Data JPA repository
├── entity/
│   └── Employee.java
├── dto/
│   ├── EmployeeRequest.java / EmployeeResponse.java
│   └── ChatRequest.java / ChatResponse.java / DocumentIngestRequest.java
├── config/
│   └── AiConfig.java             # ChatClient + VectorStore beans
└── exception/
    ├── ResourceNotFoundException.java
    ├── DuplicateResourceException.java
    └── GlobalExceptionHandler.java
```

## Setup

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL (or MariaDB) running locally
- An OpenAI API key (or any Spring-AI-supported provider) for the RAG endpoints

### 2. Configure the database
Create a database (or let `createDatabaseIfNotExist=true` in `application.yml` do it),
and update the credentials in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hr_ai_db?createDatabaseIfNotExist=true
    username: root
    password: root
```

### 3. Set your LLM API key
Never hardcode it — export it as an environment variable:

```bash
export OPENAI_API_KEY=sk-your-key-here
```

### 4. Run the app
```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

## API Reference

### Employee CRUD

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/employees` | Create employee |
| GET | `/api/v1/employees` | List all employees |
| GET | `/api/v1/employees/{id}` | Get employee by id |
| GET | `/api/v1/employees/department/{dept}` | Filter by department |
| GET | `/api/v1/employees/search?name=xyz` | Search by name |
| PUT | `/api/v1/employees/{id}` | Update employee |
| DELETE | `/api/v1/employees/{id}` | Delete employee |

Example create request:
```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
        "fullName": "Jane Doe",
        "email": "jane.doe@peoplehum.com",
        "department": "Engineering",
        "designation": "Backend Developer",
        "dateOfJoining": "2026-01-15",
        "salary": 60000
      }'
```

### RAG Chatbot (AI)

**1. Ingest an HR policy document** (chunks it, embeds it, stores it in the vector store):
```bash
curl -X POST http://localhost:8080/api/v1/ai/documents \
  -H "Content-Type: application/json" \
  -d '{
        "title": "Leave Policy",
        "content": "Employees are entitled to 18 paid leaves per year, including 12 casual leaves and 6 sick leaves. Unused casual leaves can be carried forward up to a maximum of 10 days into the next calendar year."
      }'
```

**2. Ask a question** (answered using only the ingested context — this is RAG):
```bash
curl -X POST http://localhost:8080/api/v1/ai/ask \
  -H "Content-Type: application/json" \
  -d '{ "question": "How many paid leaves do I get per year?" }'
```

Response:
```json
{
  "answer": "You are entitled to 18 paid leaves per year: 12 casual leaves and 6 sick leaves. Up to 10 unused casual leaves can be carried forward to the next year.",
  "sourcesUsed": ["Leave Policy"]
}
```

## How the RAG pipeline works (for interview talking points)

1. **Ingest**: raw policy text → split into token-sized chunks (`TokenTextSplitter`) →
   each chunk embedded into a vector → stored in the `VectorStore`.
2. **Retrieve**: an incoming question is embedded the same way, then a similarity
   search finds the top-K most relevant chunks (`SearchRequest` with a similarity
   threshold, so irrelevant matches are filtered out).
3. **Augment + Generate**: the retrieved chunks are injected into the prompt as
   grounding context, and the `ChatClient` (LLM) is instructed to answer *only*
   from that context — this is what keeps the model from hallucinating.

This is the same pattern used in production "agentic" HR/knowledge assistants,
just swap `SimpleVectorStore` for a persistent store (PGVector, Redis, Elasticsearch)
and it's production-ready.

## Next steps to extend this project
- Swap `SimpleVectorStore` for `PgVectorStore` or `ElasticsearchVectorStore` (persistent)
- Add JWT-based authentication for the API
- Add multi-turn conversation memory to the chatbot (Spring AI `ChatMemory`)
- Add function/tool calling so the assistant can query the `EmployeeRepository`
  directly (e.g. "How many people are on leave in Engineering?") — this is the
  step from RAG toward true **agentic AI**
- Containerize with Docker + docker-compose (app + MySQL)
