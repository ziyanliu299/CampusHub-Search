# CampusHub Search

An Elasticsearch-powered course search subsystem for [CampusHub](https://github.com/ziyanliu299/CampusHub). MySQL stays the source of truth, Elasticsearch serves as a read model optimized for search, and index rebuilds run as asynchronous, trackable jobs.

## Features

- **Course search API** with keyword queries, filters, pagination and sorting
- **Decoupled search model**: a dedicated `CourseSearchDocument` keeps the search index independent from the JPA entities
- **Asynchronous reindexing**: rebuild jobs are persisted in MySQL and move through `PENDING → RUNNING → SUCCESS / FAILED`, with endpoints to trigger a job and check its status
- **One-command local environment**: MySQL, Elasticsearch and Kibana via Docker Compose

## Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot, Spring Data JPA |
| Search | Elasticsearch, Kibana |
| Database | MySQL |
| Infra | Docker, Docker Compose |

## Architecture

```mermaid
flowchart LR
    Client -- "search request" --> API[Search API]
    API --> ES[(Elasticsearch<br/>read model)]
    Client -- "trigger reindex" --> JobAPI[Reindex Job API]
    JobAPI -- "create job (PENDING)" --> DB[(MySQL<br/>source of truth)]
    Worker[Reindex worker] -- "poll + update status" --> DB
    Worker -- "read courses" --> DB
    Worker -- "bulk index documents" --> ES
```

## Key Design Decisions

### DB as source of truth, ES as read model

All writes go to MySQL. Elasticsearch holds a denormalized copy built for search, so it can always be rebuilt from the database. This keeps the write path simple and transactional, while search gets full-text matching and fast filtering without adding load to MySQL.

### A separate search document

`CourseSearchDocument` has its own field mappings instead of reusing the JPA entity:

| Field type | Used for |
|---|---|
| `text` | Full-text search fields such as course title and description |
| `keyword` | Exact-match filters and sorting, e.g. course code or department |
| `date` | Date range filters and sorting |
| `integer` | Numeric filters such as credits or capacity |

Changing the database schema therefore does not silently break the index, and the index can evolve for search needs without touching the core domain model.

### Reindexing as a tracked async job

A full rebuild can take time, so it doesn't run inside the HTTP request. Triggering a reindex creates a row in a `reindex_job` table and returns immediately with a job ID. A worker picks up the job and updates its state:

```
PENDING → RUNNING → SUCCESS
                  ↘ FAILED
```

Because job state lives in MySQL, progress survives application restarts and can be checked at any time through the status endpoint.

## Getting Started

### Prerequisites

- Java 17+
- Docker and Docker Compose

### Run

```bash
# start MySQL, Elasticsearch and Kibana
docker compose up -d

# start the application
./mvnw spring-boot:run
```

Kibana is available at `http://localhost:5601` for inspecting the index.

### Example requests

```bash
# search courses
curl "http://localhost:8080/api/courses/search?q=database&page=0&size=10"

# trigger a full reindex
curl -X POST "http://localhost:8080/api/search/reindex"

# check job status
curl "http://localhost:8080/api/search/reindex/{jobId}"
```

## Related

- [CampusHub](https://github.com/ziyanliu299/CampusHub): the core student management and course enrollment system
