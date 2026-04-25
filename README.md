# Techstars Jobs Scraper Service

## Overview
This is a Spring Boot microservice designed to autonomously scrape, synchronize, and expose job postings from the jobs.techstars.com platform. It features a multithreaded background parser, a relational database state management system, and a RESTful API for downstream consumption.

## Architecture & Features

* **Multithreaded Data Ingestion:** Utilizes `OkHttp` for efficient network requests and a fixed-thread pool `ExecutorService` with `CompletableFuture` to process and persist parsed data concurrently.
* **State Synchronization & Deduplication:** * The service iterates through all available paginated endpoints to fetch the complete dataset.
    * Prior to concurrent processing, the payload is deduplicated in memory using the `id` field. This prevents `Unique Constraint Violation` exceptions (race conditions) that occur when a paginated API returns the same item on multiple pages due to real-time shifting of records.
    * Records missing from the latest fetch are soft-deleted (`is_active = false`) via a bulk update query, preserving referential integrity.
* **External Logging:** Integrates with the Google Sheets API to log batch execution metrics (start time, end time, total processed records).
* **REST API:** Exposes endpoints for data retrieval with built-in pagination and filtering.

## API Usage

The API documentation is auto-generated via Springdoc OpenAPI and is available at `/swagger-ui/index.html` when the application is running.

### Search and Filtering
The primary endpoint `GET /api/vacancies` supports a `location` query parameter.
* **Behavior:** The search performs a case-insensitive `LIKE %location%` query against the concatenated location string.
* **Example:** Passing `?location=remote` will return all vacancies containing the word "remote" in any of their defined geographic locations.

### Execution Statistics in Google Sheets
**Link:** [Parsing Statistics Audit](https://docs.google.com/spreadsheets/d/1IFMB9J9dNZmQ1TRIvlgqvM7IkpjgtVhLPKggHh-JNZk/edit?usp=sharing)

### Dump can be found in vacancies.csv