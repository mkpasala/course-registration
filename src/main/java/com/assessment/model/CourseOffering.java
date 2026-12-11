
package com.assessment.model;

import java.util.Objects;
import java.util.Set;

public record CourseOffering(
        String courseId,
        String title,
        int capacity,
        Set<String> requiredPrerequisiteCourseIds
) {
    public CourseOffering {
        Objects.requireNonNull(courseId, "Course ID cannot be null");
        Objects.requireNonNull(title, "Course title cannot be null");
        Objects.requireNonNull(requiredPrerequisiteCourseIds,
                "Prerequisites cannot be null");

        if (courseId.isBlank()) {
            throw new IllegalArgumentException("Course ID cannot be blank");
        }

        if (title.isBlank()) {
            throw new IllegalArgumentException("Course title cannot be blank");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero");
        }

        requiredPrerequisiteCourseIds =
                Set.copyOf(requiredPrerequisiteCourseIds);
    }
}
