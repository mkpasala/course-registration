
package com.assessment.model;

import java.time.Instant;
import java.util.Objects;

public record WaitlistEntry(
        String courseId,
        String learnerId,
        long sequenceNumber,
        Instant addedAt
) {
    public WaitlistEntry {
        Objects.requireNonNull(courseId, "Course ID cannot be null");
        Objects.requireNonNull(learnerId, "Learner ID cannot be null");
        Objects.requireNonNull(addedAt, "Waitlist time cannot be null");

        if (courseId.isBlank() || learnerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Course ID and learner ID cannot be blank"
            );
        }

        if (sequenceNumber <= 0) {
            throw new IllegalArgumentException(
                    "Sequence number must be positive"
            );
        }
    }
}
