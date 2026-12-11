# AI Usage Record – Course Registration and Waitlist Management

## 1. Purpose

AI assistance was used during the development of the Course Registration and Waitlist Management application to support technical design, implementation planning, code development, testing strategy and documentation.

The developer reviewed the suggestions, made implementation decisions and verified the resulting application through automated tests and manual API execution.

## 2. AI-Assisted Engineering Activities

| Activity | AI assistance |
|---|---|
| Architecture design | Discussed layered architecture and separation of controller, service, repository and domain responsibilities. |
| Domain modeling | Reviewed course, learner, enrollment, waitlist and operation-result models. |
| Business logic | Developed the enrollment, prerequisite validation, duplicate prevention, drop and FIFO promotion workflows. |
| Concurrency | Discussed atomicity risks in concurrent enrollment and the use of `ReentrantLock`. |
| REST API | Planned HTTP endpoints, request/response DTOs and HTTP status mapping. |
| Testing | Developed test scenarios for business rules, concurrency and REST controller behavior. |
| Documentation | Prepared design specification, assumptions, limitations and AI usage records. |

## 3. Representative Prompts Used

The following prompts represent the engineering activities supported by AI during development.

### Prompt 1 – Architecture and implementation planning

"Help me implement the Course Waitlist assessment using Java and Spring Boot. Explain the architecture, responsibilities of each layer, domain models and implementation steps. Keep the solution within the assessment scope."

**Outcome:**
- Established a layered architecture.
- Separated domain models, repository, service and REST controller.
- Kept the implementation focused on a single course offering.

**Decision:** Accepted the layered architecture and single-offering scope.

### Prompt 2 – Enrollment and waitlist business logic

"Implement enrollment and drop operations with prerequisite validation, duplicate prevention, FIFO waitlist promotion and clear operation results."

**Outcome:**
- Defined enrollment and waitlist statuses.
- Added prerequisite checks.
- Added duplicate enrollment and waitlist prevention.
- Implemented promotion of the earliest eligible learner.
- Documented the policy for ineligible waitlisted learners.

**Decision:** Accepted the proposed workflow and selected a skip-and-retain policy for ineligible waitlisted learners.

### Prompt 3 – Concurrency handling

"Explain how to prevent concurrent enrollment requests from exceeding course capacity. Compare a synchronized or locking approach with using ConcurrentHashMap."

**Outcome:**
- Identified the race condition in a multi-step check-and-update workflow.
- Established that concurrent collections alone do not make the complete workflow atomic.
- Introduced a `ReentrantLock` around enrollment and drop operations.

**Decision:** Accepted the single-service-instance locking approach. Distributed locking and database transactions were kept outside the current scope.

### Prompt 4 – Testing strategy

"Create tests for available capacity, full capacity, duplicate enrollment, FIFO promotion, prerequisite failure, repeated drops and concurrent enrollment."

**Outcome:**
- Added domain and service tests.
- Added a concurrent enrollment test.
- Added REST controller tests using MockMvc.

**Decision:** Accepted the test scenarios and verified the implementation through Maven test execution.

### Prompt 5 – REST API design

"Expose the enrollment and drop service operations through Spring MVC REST endpoints. Use request validation, DTOs and appropriate HTTP status codes."

**Outcome:**
- Added POST enrollment and DELETE drop endpoints.
- Introduced request and response DTOs.
- Mapped business outcomes to HTTP status codes.

**Decision:** Accepted the REST API structure and status mapping.

## 4. Suggestions Accepted, Modified and Excluded

| AI suggestion or proposal | Decision | Reason |
|---|---|---|
| Use layered architecture | Accepted | Keeps responsibilities separated and improves testability. |
| Use in-memory repository | Accepted | Appropriate for the single-offering assessment scope. |
| Use Spring Boot WebMVC | Accepted | Provides a straightforward REST API. |
| Use `ReentrantLock` | Accepted | Protects multi-step enrollment and promotion operations within one JVM service instance. |
| Retain ineligible waitlist entries while skipping them during promotion | Accepted as a design assumption | Allows future eligibility re-evaluation and consistent promotion behavior. |
| Add a concurrency test | Accepted | Provides evidence that capacity is not exceeded under concurrent requests. |
| Add demo data through `CommandLineRunner` | Accepted | Makes the API straightforward to demonstrate locally. |
| Introduce a database and distributed locking | Deferred | Would add infrastructure beyond the current assessment scope. |
| Build a frontend or configurable policy engine | Excluded | Not necessary for the requested assessment. |

## 5. Files and Decisions Informed by AI Assistance

AI assistance informed the design and implementation of the following files:

### Application and configuration
- `CourseRegistrationApplication.java`
- `config/DemoDataConfig.java`

### Domain models
- `model/CourseOffering.java`
- `model/Learner.java`
- `model/Enrollment.java`
- `model/WaitlistEntry.java`
- `model/EnrollmentStatus.java`
- `model/EnrollmentResult.java`
- `model/DropStatus.java`
- `model/DropResult.java`

### Repository and service
- `repository/CourseRegistrationRepository.java`
- `service/EnrollmentService.java`

### REST API
- `controller/EnrollmentController.java`
- `dto/EnrollmentRequest.java`
- `dto/ApiResponse.java`

### Tests
- `model/LearnerTest.java`
- `service/EnrollmentServiceTest.java`
- `controller/EnrollmentControllerTest.java`

The existing Spring Boot application context test was also used during verification.

## 6. Verification Evidence

The implementation was verified through automated tests and manual HTTP requests.

### Automated tests

Latest recorded Maven test execution:

| Test area | Tests |
|---|---:|
| Spring Boot context | 1 |
| Domain model | 2 |
| Enrollment service | 12 |
| REST controller | 4 |
| **Total** | **19** |

Result:
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven build: SUCCESS

### Manual API verification

The application was started locally using:

`./mvnw spring-boot:run`

The following scenarios were executed using curl:

| Scenario | Observed result |
|---|---|
| Enroll L001 | 201 Created – ENROLLED |
| Enroll L002 | 201 Created – WAITLISTED |
| Enroll L003 | 201 Created – WAITLISTED |
| Enroll L004 without required prerequisite | 422 – PREREQUISITE_NOT_MET |
| Drop L001 | 200 OK – L002 promoted |

The manual test confirmed FIFO promotion through the REST API.

## 7. Developer Review and Responsibility

AI-generated suggestions were treated as engineering assistance rather than automatically accepted implementation decisions.

The developer:
- Reviewed the proposed architecture and business rules.
- Selected the ineligible-learner skip-and-retain policy.
- Reviewed concurrency implications.
- Integrated the implementation into the Spring Boot project.
- Executed automated tests.
- Started the application and verified the REST endpoints manually.
- Recorded the implementation assumptions and limitations.

The final implementation and design decisions remain the developer's responsibility.