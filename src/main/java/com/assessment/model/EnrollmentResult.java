package com.assessment.model;

public record EnrollmentResult(
        EnrollmentStatus status,
        String message
) {
}