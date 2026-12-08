# CarrierPilot — Multi-Tenant Job Application Tracking System API

CarrierPilot is a backend REST API built with **Java 21** and **Spring Boot 4** that helps job seekers organize, track, and manage their entire job search pipeline in one place—from target companies and job openings to application statuses and multi-round interview schedules—with strict per-user data isolation secured by **JWT authentication**.

---

## Table of Contents

- [Problem Statement & Solution](#problem-statement--solution)
- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture & Data Model](#architecture--data-model)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Environment Variables](#environment-variables)
  - [Run Locally with Maven](#run-locally-with-maven)
  - [Run with Docker](#run-with-docker)
- [API Documentation (Swagger UI)](#api-documentation-swagger-ui)
- [API Endpoints Reference](#api-endpoints-reference)
  - [Authentication (`/api/users`)](#1-authentication-apiusers)
  - [Companies (`/api/companies`)](#2-companies-apicompanies)
  - [Jobs (`/api/companies/{companyId}/jobs`)](#3-jobs-apicompaniescompanyidjobs)
  - [Applications (`/api/applications`)](#4-applications-apiapplications)
  - [Interviews (`/api/applications/{applicationId}/interviews`)](#5-interviews-apiapplicationsapplicationidinterviews)
- [Application Status Lifecycle](#application-status-lifecycle)
- [Validation & Error Handling](#validation--error-handling)

---

## Problem Statement & Solution

### The Problem
During an active job search, candidates apply across multiple portals, track roles in scattered spreadsheets, and store interview links and notes across emails and calendars. This creates several common pain points:
- **Fragmented context:** Losing track of which role belongs to which company, when an application was submitted, or what notes were recorded.
- **No structured pipeline visibility:** Difficulty tracking where an application stands between initial submission, recruiter outreach, shortlisting, interviews, and final offer/rejection.
- **Scattered interview details:** Forgetting interview round names, timestamps, formats, meeting links, and post-interview feedback across multiple rounds.
- **Multi-user privacy risks:** In shared multi-user backends, failing to verify resource ownership on every query allows one user to view or modify another user's records (IDOR / cross-tenant data leaks).

### How CarrierPilot Solves It
CarrierPilot provides a structured, relational, and secure REST API tailored to the real-world job hunt workflow:
1. **Hierarchical Entity Tracking:** Connects `User` → `Company` → `Job` → `Application` → `Interview` so every job opening, application, and interview round stays linked to its parent context.
2. **7-Stage Application Lifecycle:** Standardizes progress tracking using the `ApplicationStatus` enum from `APPLIED` through `INTERVIEW_SCHEDULED` to `OFFER_RECIEVED` or `REJECTED`.
3. **Dedicated Multi-Round Interview Logs:** Tracks each interview round (`roundName`, `interviewDate`, `interviewType`, `meetingLink`, `status`, `feedBack`) directly under its parent application.
4. **Strict Multi-Tenant Isolation:** Every service operation resolves the authenticated user from the JWT token (`Authentication.getName()`) and enforces ownership checks (`findByIdAndUser`, `findByIdAndApplication`, and parent-entity verification) before reading, updating, or deleting any record.

---

## Key Features

- **Stateless JWT Authentication:** User registration with BCrypt password hashing (`BCryptPasswordEncoder`) and login issuing signed HS256 JWT tokens (`24h` default expiration).
- **Multi-Tenant Resource Isolation:** Users can only access and manage companies, jobs, applications, and interviews belonging to their own account.
- **Full CRUD Workflows:** Complete create, read, list, update, and delete REST endpoints for Companies, Jobs, Applications, and Interviews.
- **DTO Separation:** Request and response DTOs prevent exposing internal JPA entities (such as hashed passwords or user relationships) over the API.
- **Bean Validation & Centralized Exception Handling:** Validates incoming payloads with Jakarta Validation annotations and returns structured error responses via `@RestControllerAdvice`.
- **Interactive OpenAPI / Swagger UI:** Pre-configured with `bearerAuth` JWT support for instant endpoint testing.
- **Containerized Deployment:** Multi-stage `Dockerfile` using Maven 3.9.6 + Eclipse Temurin 21 JRE, ready for platforms such as Render.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 21 |
| **Framework** | Spring Boot `4.1.2` (`spring-boot-starter-webmvc`) |
| **Persistence** | Spring Data JPA / Hibernate (`spring-boot-starter-data-jpa`) |
| **Database** | MySQL (`mysql-connector-j`) |
| **Security** | Spring Security (`SessionCreationPolicy.STATELESS`), BCrypt, `jjwt` `0.11.5` (HS256) |
| **Validation** | `spring-boot-starter-validation` (Jakarta Bean Validation) |
| **API Docs** | Springdoc OpenAPI (`springdoc-openapi-starter-webmvc-ui` `2.8.3`) |
| **Build & Packaging** | Maven Wrapper (`mvnw` / `mvnw.cmd`), Docker (`eclipse-temurin:21`) |

---

## Architecture & Data Model

CarrierPilot follows a layered **Controller → Service → Repository → Entity** architecture organized by feature domain (`user`, `company`, `job`, `application`, `interview`), supported by shared `security`, `config`, and `exception` packages.

```mermaid
erDiagram
    USERS ||--o{ COMPANY : "owns (userId)"
    COMPANY ||--o{ JOB : "lists (company_id)"
    USERS ||--o{ APPLICATION : "submits (userId)"
    JOB ||--o{ APPLICATION : "receives (jobId)"
    APPLICATION ||--o{ INTERVIEWS : "schedules (application_Id)"

    USERS {
        bigint userId PK
        string email UK
        string password
        string role
    }
    COMPANY {
        bigint id PK
        bigint userId FK
        string companyName
        string industry
        string website
        string location
        string description
    }
    JOB {
        bigint id PK
        bigint company_id FK
        string jobTitle
        string jobType
        string location
        string salary
        string description
    }
    APPLICATION {
        bigint id PK
        bigint jobId FK
        bigint userId FK
        date appliedDate
        string status
        string notes
    }
    INTERVIEWS {
        bigint id PK
        bigint application_Id FK
        string roundName
        datetime interviewDate
        string interviewType
        string meetingLink
        string status
        string feedBack
    }
```

---

## Project Structure

```text
CarrierPilot/
├── Dockerfile
├── mvnw / mvnw.cmd
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/carrierpilot/
    │   │   ├── CarrierPilotApplication.java
    │   │   ├── application/
    │   │   │   ├── Application.java
    │   │   │   ├── ApplicationController.java
    │   │   │   ├── ApplicationRepository.java
    │   │   │   ├── ApplicationService.java
    │   │   │   ├── ApplicationServiceImpl.java
    │   │   │   ├── ApplicationStatus.java
    │   │   │   └── dto/ (ApplicationRequestDTO, ApplicationResponseDTO)
    │   │   ├── company/
    │   │   │   ├── Company.java
    │   │   │   ├── CompanyController.java
    │   │   │   ├── CompanyRepository.java
    │   │   │   ├── CompanyService.java
    │   │   │   ├── CompanyServiceImpl.java
    │   │   │   └── dto/ (CompanyRequestDTO, CompanyResponseDTO)
    │   │   ├── config/
    │   │   │   ├── PasswordConfig.java
    │   │   │   └── SwaggerConfig.java
    │   │   ├── exception/
    │   │   │   ├── EmailAlreadyExistsException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── interview/
    │   │   │   ├── Interview.java
    │   │   │   ├── InterviewController.java
    │   │   │   ├── InterviewRepository.java
    │   │   │   ├── InterviewService.java
    │   │   │   ├── InterviewServiceImpl.java
    │   │   │   └── dto/ (InterviewRequestDTO, InterviewResponseDTO)
    │   │   ├── job/
    │   │   │   ├── Job.java
    │   │   │   ├── JobController.java
    │   │   │   ├── JobRepository.java
    │   │   │   ├── JobService.java
    │   │   │   ├── JobServiceImpl.java
    │   │   │   └── dto/ (JobRequestDTO, JobResponseDTO)
    │   │   ├── security/
    │   │   │   ├── JWTAuthenticationFilter.java
    │   │   │   ├── JwtService.java
    │   │   │   └── SecurityConfig.java
    │   │   └── user/
    │   │       ├── User.java
    │   │       ├── UserController.java
    │   │       ├── UserRepository.java
    │   │       ├── UserService.java
    │   │       ├── UserServiceImpl.java
    │   │       └── dto/ (AuthResponseDTO, LoginRequestDTO, RegisterRequestDTO, UserResponseDTO)
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/carrierpilot/CarrierPilot/CarrierPilotApplicationTests.java
```

---

## Getting Started

### Prerequisites
- **Java 21** (JDK 21)
- **MySQL 8.x** (running locally or accessible remotely)
- **Maven** (optional — Maven Wrapper `./mvnw` / `mvnw.cmd` is included)
- **Docker** (optional, for containerized builds)

### Environment Variables
`src/main/resources/application.properties` supports environment variable overrides with local defaults:

| Variable | Description | Default in `application.properties` |
| :--- | :--- | :--- |
| `DB_URL` | JDBC connection URL for MySQL | `jdbc:mysql://localhost:3306/CarrierPilot` |
| `DB_USERNAME` | MySQL database username | `root` |
| `DB_PASSWORD` | MySQL database password | Local fallback configured in properties *(override in production)* |
| `JWT_SECRET` | HMAC-SHA256 signing key for JWTs | Local fallback configured in properties *(override in production)* |

> **Note:** Make sure the `CarrierPilot` MySQL schema exists before starting the application (`CREATE DATABASE CarrierPilot;`). Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update` and will create/update tables automatically on startup.

### Run Locally with Maven

1. **Clone the repository**
   ```bash
   git clone https://github.com/shubhambhandari24/CarrierPilot.git
   cd CarrierPilot
   ```

2. **Create the MySQL database**
   ```sql
   CREATE DATABASE IF NOT EXISTS CarrierPilot;
   ```

3. **Set environment variables (recommended)**
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/CarrierPilot"
   export DB_USERNAME="root"
   export DB_PASSWORD="your_mysql_password"
   export JWT_SECRET="your_long_hmac_sha256_secret_key"
   ```

4. **Run the application**
   - On Linux/macOS:
     ```bash
     ./mvnw spring-boot:run
     ```
   - On Windows:
     ```powershell
     mvnw.cmd spring-boot:run
     ```

The server starts on **`http://localhost:8080`**.

### Run with Docker

```bash
docker build -t carrierpilot .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/CarrierPilot" \
  -e DB_USERNAME="root" \
  -e DB_PASSWORD="your_mysql_password" \
  -e JWT_SECRET="your_long_hmac_sha256_secret_key" \
  carrierpilot
```

---

## API Documentation (Swagger UI)

Once the application is running, explore and test all endpoints interactively via Swagger UI:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (or `/swagger-ui/index.html`)
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs`

To authorize protected requests in Swagger UI:
1. Call `POST /api/users/register` and `POST /api/users/login` to obtain a JWT `token`.
2. Click **Authorize** at the top of Swagger UI and paste **only the JWT token** (Swagger prepends `Bearer ` automatically).

---

## API Endpoints Reference

All endpoints except `/api/users/register`, `/api/users/login`, and Swagger/OpenAPI routes require an `Authorization: Bearer <token>` header.

### 1. Authentication (`/api/users`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/users/register` | Public | Register a new user account (`USER` role) |
| `POST` | `/api/users/login` | Public | Authenticate user and return a JWT token |

**Example — Register (`POST /api/users/register`)**
```json
{
  "email": "jane.doe@example.com",
  "password": "StrongPassword123"
}
```
*Validation:* `email` must be non-blank and valid; `password` must be non-blank and at least 8 characters.

**Example — Login Response (`200 OK`)**
```json
{
  "email": "jane.doe@example.com",
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

### 2. Companies (`/api/companies`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/companies` | Bearer JWT | Create a new company for the authenticated user |
| `GET` | `/api/companies` | Bearer JWT | List all companies owned by the authenticated user |
| `GET` | `/api/companies/{id}` | Bearer JWT | Get a specific company by ID (user-scoped) |
| `PUT` | `/api/companies/{id}` | Bearer JWT | Update an existing company by ID (user-scoped) |
| `DELETE` | `/api/companies/{id}` | Bearer JWT | Delete a company by ID (user-scoped) |

**Example — Create / Update Company**
```json
{
  "companyName": "Acme Corp",
  "website": "https://acme.example.com",
  "industry": "Cloud Software",
  "location": "Bengaluru, India",
  "description": "Enterprise SaaS platform building developer tools."
}
```
*Validation:* `companyName` is required (max 100 chars); `description` is required (max 200 chars in request validation).

---

### 3. Jobs (`/api/companies/{companyId}/jobs`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/companies/{companyId}/jobs` | Bearer JWT | Add a job under a user-owned company |
| `GET` | `/api/companies/{companyId}/jobs` | Bearer JWT | List all jobs for a user-owned company |
| `GET` | `/api/companies/{companyId}/jobs/{jobId}` | Bearer JWT | Get a specific job under a company |
| `PUT` | `/api/companies/{companyId}/jobs/{jobId}` | Bearer JWT | Update a job under a company |
| `DELETE` | `/api/companies/{companyId}/jobs/{jobId}` | Bearer JWT | Delete a job under a company |

**Example — Create / Update Job**
```json
{
  "jobTitle": "Backend Software Engineer",
  "jobType": "Full-Time",
  "location": "Remote",
  "salary": "18 LPA",
  "description": "Build and scale Java/Spring Boot microservices."
}
```

---

### 4. Applications (`/api/applications`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/applications` | Bearer JWT | Create a job application linked to a `jobId` |
| `GET` | `/api/applications` | Bearer JWT | List all applications for the authenticated user |
| `GET` | `/api/applications/{id}` | Bearer JWT | Get a specific application by ID (user-scoped) |
| `PUT` | `/api/applications/{id}` | Bearer JWT | Update application `status` and/or `notes` |
| `DELETE` | `/api/applications/{id}` | Bearer JWT | Delete an application by ID (user-scoped) |

**Example — Create Application**
```json
{
  "jobId": 1,
  "appliedDate": "2026-04-10",
  "status": "APPLIED",
  "notes": "Applied via company careers page with referral."
}
```

**Response (`ApplicationResponseDTO`)** includes `id`, `jobId`, `jobtitle`, `companyName`, `appliedDate`, `status`, and `notes`.

---

### 5. Interviews (`/api/applications/{applicationId}/interviews`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/applications/{applicationId}/interviews` | Bearer JWT | Schedule an interview round for an application |
| `GET` | `/api/applications/{applicationId}/interviews` | Bearer JWT | List all interview rounds for an application |
| `GET` | `/api/applications/{applicationId}/interviews/{id}` | Bearer JWT | Get a specific interview round by ID |
| `PUT` | `/api/applications/{applicationId}/interviews/{id}` | Bearer JWT | Update interview schedule, status, link, or feedback |
| `DELETE` | `/api/applications/{applicationId}/interviews/{id}` | Bearer JWT | Delete an interview round |

**Example — Schedule / Update Interview**
```json
{
  "roundName": "Technical Round 1",
  "interviewDate": "2026-04-18T14:30:00",
  "interviewType": "Virtual",
  "meetingLink": "https://meet.example.com/abc-xyz",
  "status": "SCHEDULED",
  "feedback": "Focus on Spring Boot, JPA, and system design."
}
```

---

## Application Status Lifecycle

Each job application tracks its stage using the `ApplicationStatus` enum (case-insensitive on input):

| Status | Meaning |
| :--- | :--- |
| `APPLIED` | Initial application submitted |
| `RESUME_VIEWED` | Application/resume reviewed by recruiter or hiring team |
| `RECRUITER_CONTACTED` | Recruiter reached out for screening or next steps |
| `SHORTLISTED` | Candidate shortlisted for the role |
| `INTERVIEW_SCHEDULED` | One or more interview rounds scheduled |
| `OFFER_RECIEVED` | Job offer extended |
| `REJECTED` | Application closed / rejected |

---

## Validation & Error Handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) translates common application errors into HTTP responses:

- **`400 Bad Request`** (`MethodArgumentNotValidException`) — Returns a JSON map of `{ "fieldName": "validation message" }` when `@Valid` constraints fail.
- **`409 Conflict`** (`EmailAlreadyExistsException`) — Returned when attempting to register with an already-registered email address.
- **`404 Not Found`** (`RuntimeException`) — Returned when a requested resource is missing or not owned by the authenticated user (or on invalid login credentials).
