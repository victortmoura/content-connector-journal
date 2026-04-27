# Content Connector for The Connector Journal

This repository contains a resilient data connector designed to fetch legacy CMS content from a REST API (`DummyJSON`) and transform it into a searchable document format.

## How to Run

This project is built using Java 17 and Spring Boot (Gradle).

To run the connector locally via the command line:
`./gradlew bootRun`

*(Note: If you are on Windows, use `gradlew.bat bootRun`)*

To run the unit tests:
`./gradlew test`

---

## Design Decisions

### Architecture & Structure
The connector utilizes an **Extract, Transform, Load (ETL)** pattern, heavily focusing on the Separation of Concerns:
1. **Client (Extract):** Handles HTTP communication, pagination state, and rate limiting.
2. **Transformer (Transform):** A pure component that maps source JSON models to the target search schema.
3. **Sink (Load):** An interface defining where the data goes. Currently implemented as a `ConsoleSink`, but easily extensible to a `SolrSink` or `KafkaSink`.
4. **Job (Orchestration):** Manages the `do-while` loop, keeping track of the cursor/skip logic.

### Document Schema
The `SearchDocument` model was designed to be flat and extensible:
* `id` (String): Standardized as a String for search index compatibility.
* `type` (String): e.g., "post". This makes the index multi-tenant/extensible if we add "comments" or "users" later.
* `title` & `content`: The core fields for full-text search and exact matching.
* `crawledAt`: An audit timestamp representing when the connector fetched the data.

### Tradeoffs & Resilience
* **Zero Data Loss (Fail-Fast):** The editor-in-chief mandated that missing content is unacceptable. If the API fails, the connector utilizes **Resilience4j** for automatic retries with exponential backoff. If max retries are exhausted, the job intentionally halts (throws an exception) rather than silently skipping the page.
* **Rate Limiting:** Implemented a Resilience4j `RateLimiter` (100 req/min). To guarantee thread-safety and shared state across the app, this was extracted into a `@Configuration` bean.
* **Native HttpClient vs. RestTemplate:** I opted to use the native Java 11+ `HttpClient` and explicitly imported the Spring Boot JSON starter. This avoids loading a heavy Tomcat web server, keeping the worker process fast and memory-efficient.

---

## Testing Approach
* **Unit Testing:** Used **JUnit 5** and **Mockito** to isolate and test the core business logic.
* **Focus Areas:** Tested the `DocumentTransformer` to ensure accurate data mapping, and the `ContentSyncJob` to verify that the pagination loop processes batches correctly and halts appropriately on fatal errors.

---

## What I'd add with more time
Given 2-3 hours for this challenge, I kept the architecture lightweight. With more time, I would introduce:
1. **Persistent State Management:** Currently, if the app crashes at page 50, it restarts at page 1. I would store the last successful `skip` cursor in a lightweight database (like Redis or SQLite) to resume cleanly.
2. **Dead Letter Queue (DLQ):** If a specific document is malformed but the API is up, I would route that single document to a Kafka topic or SQS queue for manual review, rather than halting the entire batch.
3. **Integration Tests:** Implement `WireMock` or `Testcontainers` to perform true end-to-end integration testing against a mocked DummyJSON server.
4. **Containerization:** Add a `Dockerfile` and `docker-compose.yml` to easily spin up the worker node in any environment.