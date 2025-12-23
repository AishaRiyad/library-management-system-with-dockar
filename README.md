# Library Management System

A training backend project for a Library Management System built using **Spring Boot 3**, **MySQL**, **JWT-based Security**, and **Swagger (OpenAPI)**.

The system supports books for **SALE** and **RENT**, includes an **admin approval workflow**, and provides **analytics and reporting** based on **epoch timestamps (milliseconds)**.

---

## Project Overview

This project was developed as a training application to practice:
- Clean layered architecture
- Role-based authorization
- Secure authentication using JWT
- Business logic validation
- Aggregated reporting and analytics
- Unit and controller testing without database dependency

---

## Key Features

### Authentication & Security
- JWT-based authentication
- Role-based authorization
- Supported roles:
  - **ADMIN**
    - Manages users
    - Approves and updates books
    - Views analytics and reports
  - **AUTHOR**
    - Submits books for approval
  - **CUSTOMER**
    - Buys, rents, and returns books
- No public signup for regular users
- Admin account is created via a protected bootstrap endpoint

---

### Book Management Workflow
1. **Author submits a book**
   - Status: `PENDING`
2. **Admin approves the book** and defines:
   - Book type (`SALE` or `RENT`)
   - Price (sale or rent)
   - Quantity
3. Admin can later update:
   - Title
   - Author name
   - Status
   - Prices
   - Total quantity (with safety validation)

---

### Book Operations
- Buy books (SALE)
- Rent books (RENT)
- Return rented books
- Quantities are validated and updated safely
- All timestamps are stored as epoch milliseconds

---

### Search & History
- Public search endpoint
  - Returns **APPROVED books only**
- Book history endpoint includes:
  - Total sales count
  - Total rental count
  - Last rental timestamp
  - Last return timestamp

---

### Reports & Analytics (ADMIN)
- Income report between two timestamps
- Top sold books
- Top rented books
- Dead stock (least moved books)
- Income split (sales vs rentals)

---

## Technology Stack

- Java 21
- Spring Boot 3
- Spring Security (JWT)
- Spring Data JPA
- MySQL
- Jakarta Validation
- Swagger / OpenAPI (springdoc)
- JUnit 5
- Mockito
- MockMvc

---

## Database Configuration

- Database name: `library_db`
- Database engine: MySQL
- Schema generation:
  - `spring.jpa.hibernate.ddl-auto=update`
- No database password is required by default

---

## Running the Application (Without Docker)

### 1. Create Database
```sql
CREATE DATABASE library_db;



2.Make sure your application.yaml matches your MySQL setup.
Example (no password):


spring:
  datasource:
    url: jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password:
server:
  port: 8082




3.Run:

cd library
mvn spring-boot:run



4.Swagger UI:

http://localhost:8082/swagger


-----------------------------------------------------------------------------


Run with Docker
1) Create .env (in the same folder as docker-compose.yml)

Because you are using MySQL with no password, use:

MYSQL_ALLOW_EMPTY_PASSWORD=yes
MYSQL_DATABASE=library_db

SECURITY_JWT_SECRET=change-me-super-secret-key-12345678901234567890
SECURITY_JWT_EXPIRATION_MS=864000000
SECURITY_ADMIN_SIGNUP_KEY=MY_SUPER_SECRET_ADMIN_KEY



If you decide to use a password later, replace MYSQL_ALLOW_EMPTY_PASSWORD with MYSQL_ROOT_PASSWORD=...



2) Start
cd library
docker compose up --build


-API: http://localhost:8082
-Swagger: http://localhost:8082/swagger


-----------------------------------------------------------------------


Authentication Flow
1) Create First Admin (Bootstrap)

POST /api/auth/admin-signup

Body:

{
  "username": "admin",
  "password": "admin123",
  "adminKey": "MY_SUPER_SECRET_ADMIN_KEY"
}


Response:

{ "token": "..." }




2) Login

POST /api/auth/login

Body:

{
  "username": "admin",
  "password": "admin123"
}



3) Use JWT

Add header:

Authorization: Bearer <TOKEN>



In Swagger:

Click Authorize

Paste:

Bearer <TOKEN>


---------------------------------------------------------------------


Main Endpoints
Public

-GET /api/books/search?q=...
Searches APPROVED books only.

-GET /api/books/{title}/history
Returns book history.



Auth

-POST /api/auth/admin-signup

-POST /api/auth/login



Admin - Users (ADMIN)

-POST /api/admin/users

-GET /api/admin/users



Admin - Books (ADMIN)

-POST /api/admin/books

-GET /api/admin/books/pending

-POST /api/admin/books/{title}/approve

-PUT /api/admin/books/{title}



Author - Submit Books (AUTHOR)

-POST /api/author/books



Customer Actions (Authenticated)

-POST /api/books/{title}/buy

-POST /api/books/{title}/rent

-POST /api/books/{title}/return

Body for buy/rent/return:

{ "quantity": 1 }



Reports (ADMIN)

-GET /api/admin/reports/income?fromEpoch=...&toEpoch=...



Analytics (ADMIN)

-GET /api/admin/analytics/top-sold

-GET /api/admin/analytics/top-rented

-GET /api/admin/analytics/dead-stock?limit=5

-GET /api/admin/analytics/income-split?fromEpoch=...&toEpoch=...



----------------------------------------------------------------------------


Testing

The project includes unit and controller tests to verify core business logic.

Types of Tests
-Service Layer Tests
  -JUnit 5 + Mockito
  -Repositories are mocked
  -No database is required


-Controller Tests

  -Spring MockMvc
  -Security filters are disabled or mocked where needed
  -Focus on request/response behavior


Run Tests
cd library
mvn test


Notes
-Titles are used in path variables in several endpoints.
If you face URL encoding issues with spaces, use URL-encoded titles (e.g. replace space with %20).


