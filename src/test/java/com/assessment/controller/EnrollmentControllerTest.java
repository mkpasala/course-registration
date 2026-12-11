package com.assessment.controller;

import com.assessment.model.*;
import com.assessment.repository.CourseRegistrationRepository;
import com.assessment.service.EnrollmentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EnrollmentController.class)
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @Test
    void shouldReturn201WhenEnrollmentSucceeds() throws Exception {

        when(enrollmentService.enroll("JAVA-ADV", "L001"))
                .thenReturn(new EnrollmentResult(
                        EnrollmentStatus.ENROLLED,
                        "Enrollment successful"
                ));

        mockMvc.perform(post("/api/v1/courses/JAVA-ADV/enrollments")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "learnerId": "L001"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.learnerId").value("L001"));
    }

    @Test
    void shouldReturn409WhenLearnerIsAlreadyEnrolled() throws Exception {

        when(enrollmentService.enroll("JAVA-ADV", "L001"))
                .thenReturn(new EnrollmentResult(
                        EnrollmentStatus.ALREADY_ENROLLED,
                        "Learner is already enrolled"
                ));

        mockMvc.perform(post("/api/v1/courses/JAVA-ADV/enrollments")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "learnerId": "L001"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("ALREADY_ENROLLED"));
    }

    @Test
    void shouldReturn400WhenLearnerIdIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/courses/JAVA-ADV/enrollments")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "learnerId": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(enrollmentService);
    }

    @Test
    void shouldReturn200WhenDropSucceedsAndLearnerIsPromoted()
            throws Exception {

        when(enrollmentService.drop("JAVA-ADV", "L001"))
                .thenReturn(new DropResult(
                        DropStatus.DROPPED,
                        "Enrollment dropped successfully",
                        java.util.Optional.of("L002")
                ));

        mockMvc.perform(delete(
                        "/api/v1/courses/JAVA-ADV/enrollments/L001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DROPPED"))
                .andExpect(jsonPath("$.promotedLearnerId").value("L002"));
    }
}