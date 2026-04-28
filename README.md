# Human Resource Management System Backend

This project implements the backend requested in the assignment PDF for a Human Resource Management System (HRMS). It includes employee onboarding, department management, leave approval workflow, attendance tracking, payroll generation based on attendance, employee history logs, role-based access control, validation, Swagger documentation, sample data, and service-layer unit tests.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- Bean Validation
- H2 in-memory database for quick local setup
- MySQL driver included for production-style database usage
- Springdoc OpenAPI / Swagger UI
- JUnit 5 + Mockito

## Default Credentials

- `hradmin / hradmin123` with role `HR_ADMIN`
- `manager / manager123` with role `MANAGER`
- `employee / employee123` with role `EMPLOYEE`

## Running the Project

```bash
./mvnw spring-boot:run
```

The application starts with seeded sample data.

If port `8080` is already in use, you can start the app on a different port:

```bash
SERVER_PORT=8081 ./mvnw spring-boot:run
```

## Useful URLs

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

For the H2 console, use:

- JDBC URL: `jdbc:h2:mem:hrms`
- Username: `sa`
- Password: leave blank

## Simple Postman Testing Order

If you want to test the project in a simple order, use these APIs first:

1. `GET /api/departments`
2. `GET /api/employees`
3. `GET /api/leaves`
4. `POST /api/employees`
5. `POST /api/leaves`
6. `POST /api/attendance`
7. `POST /api/payroll/generate`

### Postman Login

This project uses `Basic Auth`, not JWT token.

- For admin APIs: `hradmin / hradmin123`
- For manager APIs: `manager / manager123`
- For employee APIs: `employee / employee123`

### Best First API

Use `GET http://localhost:8080/api/departments`

Why this one first:

- No request body is needed
- Seed data is already available
- It confirms the application is running correctly
- It confirms Basic Auth is working

## Assignment Coverage

- Employee onboarding: employee creation, update, listing, lifecycle status handling
- Department management: create, update, list, delete with dependency guard
- Leave workflow: apply leave, approve/reject leave, list requests
- Attendance tracking: mark attendance and query attendance entries
- Payroll calculation: generated from working days, attendance, and approved leave
- Duplicate prevention: unique employee code and email validation
- History logs: every major employee event is recorded
- Layered architecture: controller, service, repository
- DTO-based API contract
- Global exception handling
- Validation annotations
- Logging strategy in service layer
- Service-layer unit tests

## Security Model

- `HR_ADMIN` can manage departments, employees, attendance, leave, and payroll.
- `MANAGER` can review leave requests, manage attendance, generate payroll, and view employee data.
- `EMPLOYEE` can create leave requests.

## Deliverables Included

- Source code in this repository
- Database schema and ER diagram: [`docs/database-schema.md`](docs/database-schema.md)
- Postman collection: [`postman/hrms-postman-collection.json`](postman/hrms-postman-collection.json)
- Swagger documentation through Springdoc
- Sample test data in [`src/main/resources/data.sql`](src/main/resources/data.sql)
- Setup instructions in this README

## MySQL Note

The project is configured with H2 by default so it runs immediately. The MySQL driver is included already, so the datasource can be switched in `application.properties` or an environment-specific profile if needed.
