# CampusHub Search

CampusHub Search is an extension of the original CampusHub Spring Boot + MySQL project.  
This version introduces an Elasticsearch-based search subsystem for courses, along with an asynchronous reindex workflow and Docker-based local development environment.

## Project Goal

The goal of this project is to enhance a traditional CRUD-based campus management system with search capabilities that are closer to real backend systems:

- MySQL remains the source of truth
- Elasticsearch is used as a search-oriented read model
- Reindex jobs are tracked asynchronously in MySQL
- Docker Compose standardizes the local environment

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Data Elasticsearch
- MySQL
- Elasticsearch
- Kibana
- Docker Compose

## Current Features

### 1. Course Search Read Model
A dedicated Elasticsearch document model is introduced:

- `CourseSearchDocument`

This separates database entities from search-specific indexing models.

### 2. Course Search API
Implemented search endpoint:

- `GET /api/search/courses`

Current search structure supports:
- keyword query
- filtering
- pagination
- sorting-ready structure

### 3. Async Reindex Workflow
Implemented reindex-related endpoints:

- `POST /api/search/reindex/courses`
- `GET /api/search/reindex/jobs/{id}`

A MySQL-backed `reindex_job` table is used to track async reindex tasks with:

- job type
- status
- progress
- timestamps
- error message

### 4. Background Worker
A scheduled worker consumes pending reindex jobs and updates task status:

- `PENDING`
- `RUNNING`
- `SUCCESS`
- `FAILED`

### 5. Local Infrastructure with Docker Compose
Local development environment is managed through Docker Compose:

- MySQL
- Elasticsearch
- Kibana

## Project Structure

```text
backend/
  src/main/java/com/codes/studentsystem/
    model/
    repository/
    service/
    search/
      document/
      repository/
      service/
      controller/
   ```   

## How to run
### 1. Start local infrastructure
From the project root:

    docker compose up -d
### 2. Verify Elasticsearch

    curl "http://localhost:9200/_cluster/health?pretty"
### 3. Start backend

    cd backend
    mvn spring-boot:run

## API Testing
### Search courses
    curl "http://localhost:8080/api/search/courses?q=test&page=0&size=10"
### Trigger reindex job
    curl -X POST "http://localhost:8080/api/search/reindex/courses"
### Check reindex job status
    curl "http://localhost:8080/api/search/reindex/jobs/1"


## Current Status

This project currently validates:

- local Docker environment setup

- Spring Boot ↔ MySQL connectivity

- Spring Boot ↔ Elasticsearch connectivity

- searchable document structure

- async reindex job creation and status tracking

- background worker execution flow

At the current stage, the async reindex workflow is functionally wired and validated.
The next enhancement is to index real course records from MySQL into Elasticsearch so that search endpoints return actual indexed course data.