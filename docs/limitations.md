# Limitations and Future Improvements

## 1. Overview

The Course Registration and Waitlist Management application is designed to satisfy the assessment requirements for a single course offering.

The implementation prioritizes clear business logic, maintainability, prerequisite validation, FIFO waitlist promotion and protection against concurrent enrollment requests.

The following limitations are intentional scope decisions or areas for future improvement.

## 2. Current Limitations

### 2.1 In-Memory Persistence

The repository uses Java collections (`HashMap` and `ArrayList`) to store courses, learners, enrollments and waitlist entries.

**Impact:**
- Application data is lost when the application restarts.
- Data is not shared across application instances.
- The implementation does not provide database transaction guarantees.

**Future improvement:**

Introduce a relational database such as PostgreSQL or MySQL, with appropriate primary keys, foreign keys, indexes and uniqueness constraints.

### 2.2 Single Course Offering

The implementation supports one course offering, as defined by the assessment scope.

**Impact:**
- Enrollment and waitlist storage are not designed for multiple simultaneous course offerings.
- Repository lookup keys are based on learner identifiers within the single-offering assumption.

**Future improvement:**

Introduce composite identifiers using course ID and learner ID. Extend repository operations and service logic to isolate enrollment and waitlist state by offering.

### 2.3 JVM-Local Concurrency Control

The service uses `ReentrantLock` to serialize enrollment and drop operations within one application instance.

**Impact:**
- It protects concurrent requests handled by the same service instance.
- It does not coordinate operations across multiple application instances.
- It does not survive application restarts.

**Future improvement:**

Use database transactions and suitable concurrency controls, such as row-level locking, optimistic locking or atomic capacity updates. Add database constraints to protect critical invariants.

### 2.4 Demo Data Initialization

A `CommandLineRunner` initializes one sample course and a small set of learners at application startup.

**Impact:**
- The sample data is intended for local demonstration.
- The application does not provide course or learner administration APIs.
- Data changes made during execution are not retained after restart.

**Future improvement:**

Load production data through controlled database initialization, migrations or dedicated administrative workflows.

### 2.5 Limited API Functionality

The REST API currently supports:
- Enrolling a learner.
- Dropping an enrollment.

It does not provide endpoints for:
- Creating or updating courses.
- Registering learners.
- Viewing enrollment details.
- Viewing waitlist position or status.
- Cancelling a waitlist entry.
- Listing all enrolled or waitlisted learners.

**Future improvement:**

Add only the endpoints required by future product requirements, with appropriate access controls and validation.

### 2.6 No Authentication or Authorization

The current application does not implement user authentication or role-based authorization.

**Impact:**

Any client able to reach the API can submit enrollment and drop requests.

**Future improvement:**

Integrate an identity provider and enforce authorization rules for learners, administrators and other application roles.

### 2.7 Waitlist Policy

The implementation skips an ineligible waitlisted learner during a promotion attempt but retains that learner in the waitlist.

**Impact:**

A learner who remains ineligible can continue occupying a waitlist position until becoming eligible or being removed through a future supported workflow.

**Future improvement:**

Confirm the policy with business stakeholders. Potential alternatives include removing ineligible learners, retaining them with an explicit status, or periodically re-evaluating eligibility.

The current skip-and-retain policy is an explicit implementation assumption for this assessment.

### 2.8 Limited Error Handling and Observability

The application returns business operation statuses and messages, but does not yet implement a comprehensive production error-handling and observability strategy.

**Future improvement:**
- Introduce centralized exception handling where needed.
- Standardize error response formats.
- Add structured application logs.
- Add request correlation IDs.
- Integrate metrics and health monitoring.

### 2.9 Waitlist Ordering and Persistence

Waitlist entries use an incrementing sequence number maintained by the service.

**Impact:**

The sequence counter is process-local and resets when the application restarts. Since waitlist data is also in-memory, this does not affect the current demonstration workflow.

**Future improvement:**

Persist sequence numbers in the database and generate them safely when multiple application instances can process requests.

## 3. Out of Scope

The following capabilities were intentionally excluded from this assessment implementation:

- Frontend application.
- Payment processing.
- External identity integration.
- Multi-term course registration.
- Course catalog management.
- Database deployment.
- Distributed locking infrastructure.
- Configurable business policy engine.

These capabilities are not necessary to demonstrate the requested enrollment and waitlist behavior.

## 4. Production Readiness Considerations

Before using the application in a production environment, the following improvements should be considered:

1. Replace in-memory persistence with a relational database.
2. Add transaction boundaries for enrollment, drop and promotion workflows.
3. Enforce uniqueness and capacity-related invariants at the persistence layer.
4. Implement concurrency control suitable for multiple application instances.
5. Add authentication and authorization.
6. Add centralized exception handling and structured error responses.
7. Introduce structured logging, metrics and monitoring.
8. Add integration tests using the selected database.
9. Define and confirm the waitlist eligibility policy with business stakeholders.
10. Add operational configuration and deployment procedures.

## 5. Conclusion

The current implementation is intentionally scoped to a single course offering and demonstrates the required enrollment, prerequisite validation, duplicate prevention, waitlist management, FIFO promotion and concurrent request handling within one JVM instance.

The limitations described above are acknowledged design boundaries rather than unimplemented requirements of the current assessment.