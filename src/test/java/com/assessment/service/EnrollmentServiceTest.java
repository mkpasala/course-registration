
package com.assessment.service;

import com.assessment.model.*;
import com.assessment.repository.CourseRegistrationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;


import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class EnrollmentServiceTest {

    private CourseRegistrationRepository repository;
    private EnrollmentService service;

    private CourseOffering course;

    @BeforeEach
    void setUp() {
        repository = new CourseRegistrationRepository();
        service = new EnrollmentService(repository);

        course = new CourseOffering(
                "JAVA-ADV",
                "Advanced Java",
                1,
                Set.of("JAVA-BASIC")
        );

        repository.saveCourse(course);

        repository.saveLearner(new Learner(
                "L001", "Learner One", Set.of("JAVA-BASIC")
        ));

        repository.saveLearner(new Learner(
                "L002", "Learner Two", Set.of("JAVA-BASIC")
        ));

        repository.saveLearner(new Learner(
                "L003", "Learner Three", Set.of("JAVA-BASIC")
        ));

        repository.saveLearner(new Learner(
                "L004", "Learner Four", Set.of()
        ));
    }

    @Test
    void shouldEnrollLearnerWhenSeatIsAvailable() {
        EnrollmentResult result = service.enroll("JAVA-ADV", "L001");

        assertEquals(EnrollmentStatus.ENROLLED, result.status());
        assertTrue(repository.findEnrollment("L001").isPresent());
        assertEquals(1, repository.countEnrollments());
    }

    @Test
    void shouldAddLearnerToWaitlistWhenCourseIsFull() {
        service.enroll("JAVA-ADV", "L001");

        EnrollmentResult result = service.enroll("JAVA-ADV", "L002");

        assertEquals(EnrollmentStatus.WAITLISTED, result.status());
        assertTrue(repository.isWaitlisted("L002"));
        assertEquals(1, repository.countEnrollments());
    }

    @Test
    void shouldRejectDuplicateEnrollment() {
        service.enroll("JAVA-ADV", "L001");

        EnrollmentResult result = service.enroll("JAVA-ADV", "L001");

        assertEquals(EnrollmentStatus.ALREADY_ENROLLED, result.status());
        assertEquals(1, repository.countEnrollments());
    }

    @Test
    void shouldRejectLearnerWhoHasNotCompletedPrerequisites() {
        EnrollmentResult result = service.enroll("JAVA-ADV", "L004");

        assertEquals(
                EnrollmentStatus.PREREQUISITE_NOT_MET,
                result.status()
        );

        assertEquals(0, repository.countEnrollments());
        assertFalse(repository.isWaitlisted("L004"));
    }

    @Test
    void shouldPromoteEarliestEligibleLearnerAfterDrop() {
        service.enroll("JAVA-ADV", "L001");
        service.enroll("JAVA-ADV", "L002");
        service.enroll("JAVA-ADV", "L003");

        DropResult result = service.drop("JAVA-ADV", "L001");

        assertEquals(DropStatus.DROPPED, result.status());
        assertEquals(Optional.of("L002"), result.promotedLearnerId());

        assertFalse(repository.findEnrollment("L001").isPresent());
        assertTrue(repository.findEnrollment("L002").isPresent());
        assertTrue(repository.isWaitlisted("L003"));
        assertEquals(1, repository.countEnrollments());
    }

    @Test
    void shouldSkipAndRetainIneligibleLearnerDuringPromotion() {
        service.enroll("JAVA-ADV", "L001");
        service.enroll("JAVA-ADV", "L002");
        service.enroll("JAVA-ADV", "L003");

        // L002 loses prerequisite eligibility while waiting.
        repository.saveLearner(new Learner(
                "L002", "Learner Two", Set.of()
        ));

        DropResult result = service.drop("JAVA-ADV", "L001");

        assertEquals(Optional.of("L003"), result.promotedLearnerId());

        // Ineligible L002 is retained on the waitlist.
        assertTrue(repository.isWaitlisted("L002"));
        assertFalse(repository.isWaitlisted("L003"));

        assertTrue(repository.findEnrollment("L003").isPresent());
        assertEquals(1, repository.countEnrollments());
    }

    @Test
    void shouldRejectRepeatedDrop() {
        service.enroll("JAVA-ADV", "L001");

        DropResult firstDrop = service.drop("JAVA-ADV", "L001");
        DropResult secondDrop = service.drop("JAVA-ADV", "L001");

        assertEquals(DropStatus.DROPPED, firstDrop.status());
        assertEquals(DropStatus.NOT_ENROLLED, secondDrop.status());
        assertEquals(0, repository.countEnrollments());
    }

@Test
void shouldRejectUnknownCourse() {
    EnrollmentResult result = service.enroll("UNKNOWN", "L001");

    assertEquals(EnrollmentStatus.COURSE_NOT_FOUND, result.status());
    assertEquals(0, repository.countEnrollments());
}

@Test
void shouldRejectUnknownLearner() {
    EnrollmentResult result = service.enroll("JAVA-ADV", "UNKNOWN");

    assertEquals(EnrollmentStatus.LEARNER_NOT_FOUND, result.status());
    assertEquals(0, repository.countEnrollments());
}

@Test
void shouldPreventDuplicateWaitlistEntries() {
    service.enroll("JAVA-ADV", "L001");

    EnrollmentResult first =
            service.enroll("JAVA-ADV", "L002");

    EnrollmentResult second =
            service.enroll("JAVA-ADV", "L002");

    assertEquals(EnrollmentStatus.WAITLISTED, first.status());
    assertEquals(EnrollmentStatus.ALREADY_WAITLISTED, second.status());

    long entriesForLearner = repository.findAllWaitlistEntries()
            .stream()
            .filter(entry -> entry.learnerId().equals("L002"))
            .count();

    assertEquals(1, entriesForLearner);
}

@Test
void shouldRejectDropForUnknownCourse() {
    service.enroll("JAVA-ADV", "L001");

    DropResult result = service.drop("UNKNOWN", "L001");

    assertEquals(DropStatus.COURSE_NOT_FOUND, result.status());
    assertEquals(1, repository.countEnrollments());
}


@Test
void shouldNotExceedCapacityDuringConcurrentEnrollment()
        throws Exception {

    int numberOfLearners = 10;

    // Register 10 eligible learners.
    for (int i = 1; i <= numberOfLearners; i++) {
        String learnerId = "CONCURRENT-" + i;

        repository.saveLearner(new Learner(
                learnerId,
                "Learner " + i,
                Set.of("JAVA-BASIC")
        ));
    }

    ExecutorService executor =
            Executors.newFixedThreadPool(numberOfLearners);

    CountDownLatch ready = new CountDownLatch(numberOfLearners);
    CountDownLatch start = new CountDownLatch(1);

    List<Future<EnrollmentResult>> futures = new ArrayList<>();

    try {
        for (int i = 1; i <= numberOfLearners; i++) {
            String learnerId = "CONCURRENT-" + i;

            Future<EnrollmentResult> future = executor.submit(() -> {
                ready.countDown();

                // Wait until all threads are ready.
                start.await();

                return service.enroll("JAVA-ADV", learnerId);
            });

            futures.add(future);
        }

        // Wait until all 10 threads are ready.
        ready.await();

        // Release all threads together.
        start.countDown();

        int enrolledCount = 0;
        int waitlistedCount = 0;

        for (Future<EnrollmentResult> future : futures) {
            EnrollmentResult result = future.get();

            if (result.status() == EnrollmentStatus.ENROLLED) {
                enrolledCount++;
            } else if (result.status() == EnrollmentStatus.WAITLISTED) {
                waitlistedCount++;
            }
        }

        assertEquals(1, enrolledCount);
        assertEquals(9, waitlistedCount);
        assertEquals(1, repository.countEnrollments());
        assertEquals(9, repository.findAllWaitlistEntries().size());

    } finally {
        executor.shutdownNow();
    }
}


}
