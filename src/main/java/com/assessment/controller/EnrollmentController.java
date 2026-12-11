package com.assessment.controller;

import com.assessment.dto.ApiResponse;
import com.assessment.dto.EnrollmentRequest;
import com.assessment.model.DropResult;
import com.assessment.model.EnrollmentResult;
import com.assessment.service.EnrollmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> enroll(
            @PathVariable String courseId,
            @Valid @RequestBody EnrollmentRequest request) {

        EnrollmentResult result =
                enrollmentService.enroll(courseId, request.learnerId());

        HttpStatus status = switch (result.status()) {
            case ENROLLED, WAITLISTED -> HttpStatus.CREATED;
            case COURSE_NOT_FOUND, LEARNER_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case ALREADY_ENROLLED, ALREADY_WAITLISTED -> HttpStatus.CONFLICT;
            case PREREQUISITE_NOT_MET -> HttpStatus.UNPROCESSABLE_ENTITY;
        };

        ApiResponse response = new ApiResponse(
                result.status().name(),
                result.message(),
                request.learnerId(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }

    @DeleteMapping("/{learnerId}")
    public ResponseEntity<ApiResponse> drop(
            @PathVariable String courseId,
            @PathVariable String learnerId) {

        DropResult result = enrollmentService.drop(courseId, learnerId);

        HttpStatus status = switch (result.status()) {
            case DROPPED -> HttpStatus.OK;
            case COURSE_NOT_FOUND, LEARNER_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case NOT_ENROLLED -> HttpStatus.CONFLICT;
        };

        ApiResponse response = new ApiResponse(
                result.status().name(),
                result.message(),
                learnerId,
                result.promotedLearnerId().orElse(null)
        );

        return ResponseEntity.status(status).body(response);
    }
}