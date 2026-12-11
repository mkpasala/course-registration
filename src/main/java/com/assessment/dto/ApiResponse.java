package com.assessment.dto;

public record ApiResponse(
        String status,
        String message,
        String learnerId,
        String promotedLearnerId
) {
}