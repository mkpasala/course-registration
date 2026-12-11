
package com.assessment.model;

import java.time.Instant;
import java.util.Objects;

public record Enrollment(
        String courseId,
        String learnerId,
        Instant enrolledAt
) {
    public Enrollment {
        Objects.requireNonNull(courseId, "Course ID cannot be null");
        Objects.requireNonNull(learnerId, "Learner ID cannot be null");
        Objects.requireNonNull(enrolledAt, "Enrollment time cannot be null");

        if (courseId.isBlank() || learnerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Course ID and learner ID cannot be blank"
            );
        }
    }
}
