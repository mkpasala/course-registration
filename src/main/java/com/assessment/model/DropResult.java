package com.assessment.model;

import java.util.Optional;

public record DropResult(
        DropStatus status,
        String message,
        Optional<String> promotedLearnerId
) {
}