
package com.assessment.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LearnerTest {

    @Test
    void shouldReturnTrueWhenAllPrerequisitesAreCompleted() {
        CourseOffering course = new CourseOffering(
                "JAVA-ADV",
                "Advanced Java",
                2,
                Set.of("JAVA-BASIC", "OOPS")
        );

        Learner learner = new Learner(
                "L001",
                "Murali",
                Set.of("JAVA-BASIC", "OOPS", "SQL")
        );

        assertTrue(learner.hasCompletedPrerequisites(course));
    }

    @Test
    void shouldReturnFalseWhenPrerequisiteIsMissing() {
        CourseOffering course = new CourseOffering(
                "JAVA-ADV",
                "Advanced Java",
                2,
                Set.of("JAVA-BASIC", "OOPS")
        );

        Learner learner = new Learner(
                "L002",
                "Ravi",
                Set.of("JAVA-BASIC")
        );

        assertFalse(learner.hasCompletedPrerequisites(course));
    }
}
