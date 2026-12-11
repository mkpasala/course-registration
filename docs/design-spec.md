# Course Registration and Waitlist Management – Design Specification

## 1. Overview

This application implements a course enrollment and waitlist management system for a single course offering.

The system supports:
- Enrolling eligible learners when seats are available.
- Adding eligible learners to a waitlist when the course is full.
- Preventing duplicate enrollment and waitlist entries.
- Dropping an existing enrollment.
- Automatically promoting the earliest eligible learner from the waitlist when a seat becomes available.
- Validating course prerequisites.
- Protecting enrollment operations against concurrent requests.

The application is implemented using Java 21 and Spring Boot 4.2.0. It exposes REST APIs and uses in-memory collections for persistence.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Build tool | Maven |
| Web layer | Spring MVC |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring MVC Test, Mockito |
| Persistence | In-memory Java collections |
| Concurrency | ReentrantLock |

No external database or frontend application is required for this implementation.

## 3. Architecture

The application follows a layered architecture.

### 3.1 Controller Layer

Package: `com.assessment.controller`

Class:
- `EnrollmentController`

Responsibilities:
- Expose enrollment and drop REST endpoints.
- Accept and validate HTTP requests.
- Invoke the enrollment service.
- Convert service results into HTTP responses.

The controller does not contain business logic.

### 3.2 Service Layer

Package: `com.assessment.service`

Class:
- `EnrollmentService`

Responsibilities:
- Validate enrollment requests.
- Check course and learner existence.
- Validate prerequisites.
- Prevent duplicate enrollment and waitlist entries.
- Allocate available seats.
- Add eligible learners to the waitlist.
- Process drops and promote eligible waitlisted learners.
- Coordinate concurrent enrollment and drop operations.

The service layer owns the business rules.

### 3.3 Repository Layer

Package: `com.assessment.repository`

Class:
- `CourseRegistrationRepository`

Responsibilities:
- Store course offerings.
- Store learner information.
- Store enrollment records.
- Store waitlist entries.
- Provide lookup, save, count and removal operations.

The repository uses Java collections:
- `HashMap` for courses.
- `HashMap` for learners.
- `HashMap` for enrollments.
- `ArrayList` for waitlist entries.

### 3.4 Domain Model

Package: `com.assessment.model`

The domain consists of:

| Model | Responsibility |
|---|---|
| `CourseOffering` | Course identifier, title, capacity and prerequisite course IDs |
| `Learner` | Learner identifier, name and completed courses |
| `Enrollment` | Course ID, learner ID and enrollment timestamp |
| `WaitlistEntry` | Course ID, learner ID, sequence number and waitlist timestamp |
| `EnrollmentResult` | Enrollment operation status and message |
| `DropResult` | Drop operation status, message and optional promoted learner ID |
| `EnrollmentStatus` | Possible enrollment outcomes |
| `DropStatus` | Possible drop outcomes |

### 3.5 DTO Layer

Package: `com.assessment.dto`

- `EnrollmentRequest`: Represents the incoming enrollment request and validates the learner ID.
- `ApiResponse`: Provides a consistent response structure containing status, message, learner ID and optional promoted learner ID.

## 4. REST API Design

Base URL:

`/api/v1/courses/{courseId}/enrollments`

### 4.1 Enroll a Learner

**Endpoint**

`POST /api/v1/courses/{courseId}/enrollments`

**Request**

```json
{
  "learnerId": "L001"
}
```

**Possible responses**

| HTTP status | Application status | Description |
|---|---|---|
| 201 Created | ENROLLED | Learner successfully enrolled |
| 201 Created | WAITLISTED | Learner added to waitlist |
| 404 Not Found | COURSE_NOT_FOUND | Course does not exist |
| 404 Not Found | LEARNER_NOT_FOUND | Learner does not exist |
| 409 Conflict | ALREADY_ENROLLED | Learner is already enrolled |
| 409 Conflict | ALREADY_WAITLISTED | Learner is already waitlisted |
| 422 Unprocessable Entity | PREREQUISITE_NOT_MET | Learner has not completed required prerequisites |
| 400 Bad Request | Validation failure | Invalid request body |

### 4.2 Drop an Enrollment

**Endpoint**

`DELETE /api/v1/courses/{courseId}/enrollments/{learnerId}`

**Possible responses**

| HTTP status | Application status | Description |
|---|---|---|
| 200 OK | DROPPED | Enrollment successfully dropped |
| 404 Not Found | COURSE_NOT_FOUND | Course does not exist |
| 404 Not Found | LEARNER_NOT_FOUND | Learner does not exist |
| 409 Conflict | NOT_ENROLLED | Learner does not have an active enrollment |

When a successful drop opens a seat, the service attempts to promote the earliest eligible learner from the waitlist.

The response includes `promotedLearnerId` when a learner is promoted; otherwise, it is null.

## 5. Enrollment Workflow

When a learner requests enrollment, the service performs the following steps:

1. Acquire the enrollment operation lock.
2. Verify that the course exists.
3. Verify that the learner exists.
4. Check whether the learner is already enrolled.
5. Check whether the learner is already waitlisted.
6. Validate the learner's prerequisites.
7. Check available course capacity.
8. If a seat is available, create an enrollment record.
9. If the course is full, create a waitlist entry with a sequence number.
10. Release the lock.

Ineligible learners are rejected and are not added to the waitlist.

## 6. Waitlist and FIFO Promotion Policy

The waitlist follows First-In, First-Out (FIFO) ordering using an incrementing sequence number.

When an enrolled learner drops the course:

1. Remove the learner's enrollment.
2. Retrieve waitlist entries in sequence-number order.
3. Check each waitlisted learner's current prerequisite eligibility.
4. Select the earliest eligible learner.
5. Remove the selected learner from the waitlist.
6. Create an enrollment record for that learner.
7. Return the promoted learner ID.

### Ineligible Learner Policy

An ineligible waitlisted learner is skipped during the current promotion attempt but remains on the waitlist.

The service continues scanning subsequent entries and promotes the earliest eligible learner.

The skipped learner may become eligible later and will be evaluated again when a future promotion is triggered.

This policy is applied consistently during promotion.

## 7. Business Invariants

The following invariants must always hold:

1. The number of enrolled learners must never exceed course capacity.
2. A learner cannot be enrolled more than once.
3. A learner cannot be simultaneously enrolled and waitlisted.
4. A learner who does not meet prerequisites cannot be enrolled or promoted.
5. A learner can have at most one waitlist entry for the course.
6. Waitlist promotion must follow FIFO ordering among eligible learners.
7. A drop operation must not remove an enrollment belonging to another learner.
8. Invalid requests and duplicate operations must not corrupt application state.

## 8. Concurrency Strategy

The enrollment service uses `java.util.concurrent.locks.ReentrantLock` to protect enrollment and drop operations.

The lock ensures that the following operations execute atomically relative to other operations using the same service instance:

- Checking available capacity.
- Checking duplicate enrollment.
- Creating enrollment records.
- Adding waitlist entries.
- Removing enrollment records.
- Promoting waitlisted learners.

A single lock protects the multi-step check-and-update workflow.

This prevents two concurrent enrollment requests from consuming the same available seat.

A concurrency test verifies that ten simultaneous enrollment requests against a course with capacity one result in exactly one enrollment and nine waitlist entries.

### Concurrency Limitation

The lock is JVM-local and protects operations only when they pass through the same `EnrollmentService` instance.

It does not provide distributed synchronization across multiple application instances.

For a production deployment with multiple instances, database transactions, appropriate locking and database-level constraints would be required.

## 9. Assumptions and Design Decisions

1. The implementation supports one course offering.
2. Course and learner data are initialized through demo configuration.
3. The repository is in-memory; data is not retained after application restart.
4. A learner must satisfy all required prerequisites before enrollment or waitlisting.
5. Duplicate enrollment and duplicate waitlist requests return explicit statuses.
6. Ineligible waitlisted learners are retained and skipped during promotion.
7. FIFO ordering is determined by the assigned waitlist sequence number.
8. Concurrent requests are serialized through the service lock. The order in which simultaneous requests receive sequence numbers depends on lock acquisition.
9. The application does not include authentication, authorization or external identity integration.

## 10. Testing Strategy

The implementation includes unit, service, concurrency and controller tests.

Test coverage includes:

- Prerequisite validation.
- Enrollment with available capacity.
- Waitlisting when the course is full.
- Duplicate enrollment prevention.
- Duplicate waitlist prevention.
- FIFO promotion.
- Skipping and retaining ineligible waitlisted learners.
- Invalid course and learner requests.
- Repeated drop operations.
- Concurrent enrollment capacity protection.
- REST API success and error responses.
- Request validation.

Latest verification results:

- Total automated tests: 19
- Failures: 0
- Errors: 0
- Skipped: 0
- Build result: SUCCESS

Manual API verification also confirmed successful enrollment, waitlisting, prerequisite rejection and FIFO promotion through HTTP requests.

## 11. Trade-offs and Future Improvements

The in-memory repository keeps the implementation simple and focused on the assessment requirements. It avoids introducing unnecessary infrastructure.

Potential production improvements include:

- Replace in-memory collections with a relational database.
- Add database transactions and concurrency-safe seat allocation.
- Add database uniqueness constraints.
- Support multiple course offerings using composite identifiers.
- Add persistent waitlist sequence generation.
- Introduce structured logging and monitoring.
- Add authentication and authorization.
- Add integration tests against a real persistence layer.

These improvements are outside the current assessment scope.