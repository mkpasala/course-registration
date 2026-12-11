
package com.assessment.model;

import java.util.Objects;
import java.util.Set;

public record Learner(
        String learnerId,
        String name,
        Set<String> completedCourseIds
) {
    public Learner {
        Objects.requireNonNull(learnerId, "Learner ID cannot be null");
        Objects.requireNonNull(name, "Learner name cannot be null");
        Objects.requireNonNull(completedCourseIds,
                "Completed courses cannot be null");

        if (learnerId.isBlank()) {
            throw new IllegalArgumentException("Learner ID cannot be blank");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException("Learner name cannot be blank");
        }

        completedCourseIds = Set.copyOf(completedCourseIds);
    }

    public boolean hasCompletedPrerequisites(CourseOffering course) {
        return completedCourseIds.containsAll(
                course.requiredPrerequisiteCourseIds()
        );
    }
}
