

## Implementation Overview

This project implements enrollment, dropping, and FIFO waitlist promotion for a single course offering using Spring Boot.

### Technology Stack

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring WebMVC
- Jakarta Bean Validation
- In-memory repository using Java collections
- JUnit 5, Mockito, and MockMvc

### Prerequisites

- JDK 21
- macOS, Linux, or Windows

### Build and Run

Run the automated tests:

```bash
./mvnw clean test
```

Start the application:

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080`.

### API Endpoints

**Enroll a learner**

```http
POST /api/v1/courses/{courseId}/enrollments
Content-Type: application/json

{
  "learnerId": "L001"
}
```

**Drop an enrollment**

```http
DELETE /api/v1/courses/{courseId}/enrollments/{learnerId}
```

### Sample Course Data

The application initializes demonstration data:

- Course: `JAVA-ADV`
- Capacity: 1
- Required prerequisite: `JAVA-BASIC`
- Eligible learners: `L001`, `L002`, `L003`
- Ineligible learner: `L004`

### Waitlist Policy

Waitlist entries are evaluated in sequence-number order. If an entry is ineligible when a seat opens, it remains on the waitlist and is skipped for that promotion attempt. The next eligible learner is promoted.

### Documentation

- [Design specification](docs/design-spec.md)
- [AI usage record](docs/ai-usage-record.md)
- [Limitations and follow-up risks](docs/limitations.md)

### Persistence and Concurrency

Data is held in memory and resets when the application restarts. A `ReentrantLock` protects enrollment, drop, and promotion operations within the running application instance.
