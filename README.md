# Issue Tracking System (ITS) — Spring Boot Microservices

A Spring Boot microservices starter for tracking **users**, **projects**, and **issues**, fronted by an **API Gateway** and registered with **Eureka**.

## High-level architecture

Clients call the **API Gateway** → gateway routes requests to the right service via Eureka service discovery.

- Eureka Server: service registry
- API Gateway: single entry point + routing
- User Service: user management + login endpoint
- Project Service: project management + fetch project issues (inter-service)
- Issue Service: issue CRUD + query endpoints (used by other services)

## Services & ports

| Service         | Port | Database   |
| --------------- | ---: | ---------- |
| eureka-server   | 8761 | —          |
| api-gateway     | 8080 | —          |
| user-service    | 8081 | user_db    |
| project-service | 8082 | project_db |
| issue-service   | 8083 | issue_db   |

## Tech stack

- Java 17, Maven
- Spring Boot 3.2.x
- Spring Web (REST)
- Spring Data JPA + MySQL
- Spring Cloud Netflix Eureka (service discovery)
- Spring Cloud Gateway (routing)
- Bean Validation (Jakarta Validation)
- springdoc-openapi (Swagger UI)

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+

## Configuration

Each service has its own `application.yml`:

- `eureka-server/src/main/resources/application.yml`
- `api-gateway/src/main/resources/application.yml`
- `user-service/src/main/resources/application.yml`
- `project-service/src/main/resources/application.yml`
- `issue-service/src/main/resources/application.yml`

Update DB credentials in each service file:

```yml
spring:
  datasource:
    username: root
    password: your_password
```

Databases are created automatically because the JDBC URLs include `createDatabaseIfNotExist=true`.

## Run the system (local)

Start services in this order (each in a separate terminal):

1. Eureka

```bash
cd its-project/eureka-server
mvn spring-boot:run
```

2. Downstream services

```bash
cd its-project/user-service
mvn spring-boot:run
```

```bash
cd its-project/project-service
mvn spring-boot:run
```

```bash
cd its-project/issue-service
mvn spring-boot:run
```

3. API Gateway (last)

```bash
cd its-project/api-gateway
mvn spring-boot:run
```

## Verify

- Eureka dashboard: http://localhost:8761
- Gateway routes (should return JSON, not 503):
  - http://localhost:8080/api/users
  - http://localhost:8080/api/projects
  - http://localhost:8080/api/issues

## API access (through gateway)

### User

- `POST /api/users` (sign up)
- `POST /api/users/login`
- `GET /api/users`
- `GET /api/users/{userId}`
- `GET /api/users/{userId}/issues` (inter-service aggregation)
- `GET /api/users/email/{email}/issues` (inter-service aggregation)

### Project

- `POST /api/projects`
- `GET /api/projects`
- `GET /api/projects/{projectId}`
- `GET /api/projects/name/{projectName}`
- `PUT /api/projects/{projectId}`
- `DELETE /api/projects/{projectId}`
- `GET /api/projects/owner/{ownerId}`
- `GET /api/projects/{projectId}/issues` (inter-service)
- `GET /api/projects/projectName/{projectName}/issues` (inter-service)

### Issue

- `POST /api/issues`
- `GET /api/issues`
- `GET /api/issues/{id}`
- `PUT /api/issues/{id}`
- `GET /api/issues/project/{projectId}` (inter-service)
- `GET /api/issues/project/name/{projectName}` (inter-service)
- `GET /api/issues/owner/{ownerId}` (inter-service)
- `GET /api/issues/assignee/{assigneeId}` (inter-service)
- `DELETE /api/issues/project/{projectId}` (cascade delete for project deletion)

## Swagger UI

- User Service: http://localhost:8081/swagger-ui.html
- Project Service: http://localhost:8082/swagger-ui.html
- Issue Service: http://localhost:8083/swagger-ui.html

## Sample requests

### Sign up

Note: `role` must be one of: `"project owner"` or `"assignee"`.

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice",
    "email": "alice@example.com",
    "password": "secret123",
    "profileImage": "https://example.com/pic.jpg",
    "role": "project owner"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "secret123"
  }'
```

### Create project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "projectName": "ITS Backend",
    "projectOwner": 1,
    "startDate": "2026-03-15",
    "endDate": "2026-06-30"
  }'
```

### Create issue

```bash
curl -X POST http://localhost:8080/api/issues \
  -H "Content-Type: application/json" \
  -d '{
    "summary": "Fix login bug",
    "description": "Login fails with special characters in password",
    "project": 1,
    "assignee": 2,
    "createdBy": 1,
    "priority": "HIGH",
    "status": "OPEN",
    "type": "BUG",
    "sprint": "Sprint-1",
    "storyPoint": 3,
    "tags": "auth,security"
  }'
```

## Validation & error responses

Services use Bean Validation (`@Valid`) and return structured error JSON on failures (via `GlobalExceptionHandler`).

Example (missing required field):

```json
{
  "timestamp": "2026-03-15T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "password": "Password is required"
  }
}
```

## Testing

Endpoint-focused controller tests use:

- JUnit 5
- Mockito (`@MockBean`)
- Spring MVC Test (`@WebMvcTest` + `MockMvc`)

Run tests per service:

```bash
cd its-project/user-service && mvn test
cd its-project/project-service && mvn test
cd its-project/issue-service && mvn test
```

## Troubleshooting

- Services not in Eureka: start Eureka first (8761), then restart the service.
- Gateway returns 503: target service not registered in Eureka yet.
- DB errors: verify MySQL is running and credentials match each `application.yml`.
- Stale class/package issues: run `mvn clean test` inside the module.
