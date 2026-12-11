package com.assessment.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollmentRequest(
        @NotBlank(message = "Learner ID is required")
        String learnerId
) {
}