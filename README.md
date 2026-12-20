# PlaceIQ — Campus Placement Drive & Eligibility Engine

PlaceIQ is a modular Spring Boot 3 backend service that manages campus placement drives, evaluates student eligibility dynamically in SQL using JPA Specifications, enforces transactional application and offer-tier upgrade workflows, and exposes real-time placement analytics.

## Key Features

- **Student & Placement Drive Management:** Full CRUD APIs with pagination, sorting, and dynamic filtering by branch, graduation year, company name, and drive status.
- **Dynamic Eligibility Engine:** Translates each drive's criteria (`minCgpa`, `maxActiveBacklogs`, `allowedBranches`, `graduationYear`, `minTenthPercent`, `minTwelfthPercent`) into composable SQL predicates via `Specification<Student>`.
- **Transactional Application & Offer Workflows:**
  - Re-verifies academic eligibility and blocks duplicate applications (both in service logic and via DB unique constraints).
  - Enforces the campus offer-tier upgrade policy (`REGULAR` < `DREAM` < `SUPER_DREAM`).
  - Validates application lifecycle transitions (`APPLIED` → `SHORTLISTED` → `INTERVIEWING` → `SELECTED` / `REJECTED`).
  - Records offers atomically while syncing the linked application to `SELECTED` and updating the student's placement status, highest offer tier, and highest CTC package.
- **Placement Analytics Dashboard:** Single-query JPQL aggregate projections for overall placement percentage, branch-wise stats, average/highest CTC package, offer distribution by tier, and upcoming active drives.
- **Developer Experience:** Jakarta Bean Validation, standardized JSON error responses via `@RestControllerAdvice`, startup data seeding (`CommandLineRunner`), H2 Console, and interactive Swagger UI.

## Tech Stack

- **Language & Runtime:** Java 17
- **Framework:** Spring Boot 3.5 (Web, Data JPA, Validation)
- **Database:** H2 (in-memory dev database, Hibernate DDL `update`)
- **API Docs:** Springdoc OpenAPI 2.8 (Swagger UI)
- **Utilities:** Lombok, Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Testing:** JUnit 5, Mockito, Spring Boot Test

## Architecture Overview

```text
+-----------------------------------------------------------------------+
|                         HTTP / REST Clients                           |
|                  (Swagger UI, curl, Frontend App)                     |
+-----------------------------------+-----------------------------------+
                                    |
                                    v
+-----------------------------------------------------------------------+
|                      Controller Layer (`controller`)                  |
|  StudentController | PlacementDriveController | ApplicationController |
|  OfferController   | DashboardController                              |
|  (@Valid DTOs + GlobalExceptionHandler via @RestControllerAdvice)     |
+-----------------------------------+-----------------------------------+
                                    |
                                    v
+-----------------------------------------------------------------------+
|                  Service Layer (`service` + `impl`)                   |
|  StudentService | PlacementDriveService | EligibilityService          |
|  ApplicationService | OfferService | DashboardService                 |
|  (@Transactional rules, state transitions, offer-tier upgrade policy) |
+-----------------------------------+-----------------------------------+
                                    |
                                    v
+-----------------------------------------------------------------------+
|         Mapper (`mapper`) & Specification (`specification`)           |
|  DTO <-> Entity mappers  |  StudentSpecification / DriveSpecification |
+-----------------------------------+-----------------------------------+
                                    |
                                    v
+-----------------------------------------------------------------------+
|                     Repository Layer (`repository`)                   |
|  Spring Data JPA + JpaSpecificationExecutor + @EntityGraph + JPQL     |
+-----------------------------------+-----------------------------------+
                                    |
                                    v
+-----------------------------------------------------------------------+
|                   H2 In-Memory Database (`placeiqdb`)                 |
+-----------------------------------------------------------------------+
```

## Database Entity Overview

| Entity / Table | Purpose | Key Constraints / Relationships |
| --- | --- | --- |
| `Student` (`students`) | Student academic profile & placement status | Unique `roll_number`, unique `email`; tracks `placed`, `highest_offer_tier`, `highest_package_lpa` |
| `PlacementDrive` (`placement_drives`) | Recruiting drive & eligibility thresholds | `@ElementCollection` join table `drive_allowed_branches`; `OfferTier` & `DriveStatus` enums |
| `Application` (`applications`) | Student application to a drive | Unique composite `(student_id, drive_id)`; lazy `@ManyToOne` to `Student` and `PlacementDrive` |
| `Offer` (`offers`) | Recorded job offer | Unique composite `(student_id, drive_id)`; optional unique `@OneToOne` to `Application` |

All entities extend `BaseEntity` (`@MappedSuperclass`) for automatic `created_at` and `updated_at` UTC timestamps via Spring Data JPA auditing.

### Application State Transitions

```text
APPLIED -> SHORTLISTED -> INTERVIEWING -> SELECTED
   |            |              |
   v            v              v
REJECTED    REJECTED       REJECTED
```

### Offer-Tier Upgrade Rule

| Current Highest Offer | Allowed Drive Applications |
| --- | --- |
| Unplaced | `REGULAR`, `DREAM`, `SUPER_DREAM` |
| `REGULAR` | `DREAM`, `SUPER_DREAM` |
| `DREAM` | `SUPER_DREAM` |
| `SUPER_DREAM` | None (highest tier reached) |

## Getting Started

### Prerequisites

- Java 17+ (`JAVA_HOME` configured)
- No global Maven installation required (uses the included Maven Wrapper)

### Run Tests

```powershell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

### Run the Application

```powershell
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Startup seeds **12 students** (CSE, IT, ECE, ME), **5 drives** (`REGULAR`, `DREAM`, `SUPER_DREAM`), **7 applications**, and **4 offers** automatically.

### Useful Local URLs

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/api-docs
- **H2 Console:** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:placeiqdb`
  - Username: `sa` (blank password)

## API Endpoints & Sample `curl` Requests

### 1. List & Filter Students

```bash
curl "http://localhost:8080/api/students?branch=CSE&graduationYear=2026&page=0&size=10&sort=cgpa,desc"
```

### 2. Create a Student

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "rollNumber": "22CSE099",
    "fullName": "Karan Verma",
    "email": "karan.verma@college.edu",
    "branch": "CSE",
    "graduationYear": 2026,
    "cgpa": 8.45,
    "activeBacklogs": 0,
    "tenthPercent": 91.0,
    "twelfthPercent": 89.5
  }'
```

### 3. List Placement Drives

```bash
curl "http://localhost:8080/api/drives?status=OPEN&page=0&size=10"
```

### 4. Query Dynamically Eligible Students for a Drive

```bash
curl "http://localhost:8080/api/drives/3/eligible-students?page=0&size=10&sort=cgpa,desc"
```

### 5. Submit an Application

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 2,
    "driveId": 3,
    "remarks": "Upgrading from REGULAR offer to DREAM drive"
  }'
```

### 6. Update Application Status

```bash
curl -X PATCH http://localhost:8080/api/applications/3/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "SELECTED",
    "remarks": "Cleared bar raiser round"
  }'
```

### 7. Record an Offer

```bash
curl -X POST http://localhost:8080/api/offers \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 4,
    "driveId": 3,
    "accepted": true
  }'
```

### 8. Placement Analytics Dashboard

```bash
curl http://localhost:8080/api/dashboard/summary
curl http://localhost:8080/api/dashboard/branch-stats
```
