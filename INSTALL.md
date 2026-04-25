# Installation and Deployment Guide

## Prerequisites
* Java 17 or higher
* Maven 3.8+
* Docker Engine and Docker Compose

## Infrastructure Setup

1.  **Initialize Database Container**
    Navigate to the project root directory where the `docker-compose.yml` file is located and execute:
    ```bash
    docker-compose up -d
    ```
    This provisions a PostgreSQL 15 instance exposed on port `5432` with the database `techjobs`. Volume mapping is configured to persist data between container restarts.

2.  **Google Configuration (Optional)**
    To enable execution logging, ensure a valid Google Service Account JSON key is accessible to the application (refer to the environment variable configuration in the main documentation) and the target `spreadsheet-id` is defined in `application.properties`.

## Application Build and Execution

1.  **Compile the Application**
    Resolve dependencies and build the executable JAR:
    ```bash
    mvn clean install
    ```

2.  **Run the Service**
    Start the Spring Boot application:
    ```bash
    mvn spring-boot:run
    ```

3.  **Verification**
    Upon successful startup, the server will bind to port `8080`. Verify operation by accessing the Swagger UI:
    `http://localhost:8080/swagger-ui/index.html`