
package com.assessment.service;

import com.assessment.model.*;
import com.assessment.repository.CourseRegistrationRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class EnrollmentService {

    private final CourseRegistrationRepository repository;

    private final ReentrantLock lock = new ReentrantLock();

    private long nextSequenceNumber = 1;

    public EnrollmentService(CourseRegistrationRepository repository) {
        this.repository = repository;
    }

    public EnrollmentResult enroll(String courseId, String learnerId) {
        lock.lock();

        try {
            Optional<CourseOffering> courseOptional =
                    repository.findCourse(courseId);

            if (courseOptional.isEmpty()) {
                return new EnrollmentResult(
                        EnrollmentStatus.COURSE_NOT_FOUND,
                        "Course not found"
                );
            }

            Optional<Learner> learnerOptional =
                    repository.findLearner(learnerId);

            if (learnerOptional.isEmpty()) {
                return new EnrollmentResult(
                        EnrollmentStatus.LEARNER_NOT_FOUND,
                        "Learner not found"
                );
            }

            CourseOffering course = courseOptional.get();
            Learner learner = learnerOptional.get();

            if (repository.findEnrollment(learnerId).isPresent()) {
                return new EnrollmentResult(
                        EnrollmentStatus.ALREADY_ENROLLED,
                        "Learner is already enrolled"
                );
            }

            if (repository.isWaitlisted(learnerId)) {
                return new EnrollmentResult(
                        EnrollmentStatus.ALREADY_WAITLISTED,
                        "Learner is already on the waitlist"
                );
            }

            if (!learner.hasCompletedPrerequisites(course)) {
                return new EnrollmentResult(
                        EnrollmentStatus.PREREQUISITE_NOT_MET,
                        "Learner has not completed all prerequisites"
                );
            }

            if (repository.countEnrollments() < course.capacity()) {
                Enrollment enrollment = new Enrollment(
                        courseId,
                        learnerId,
                        Instant.now()
                );

                repository.saveEnrollment(enrollment);

                return new EnrollmentResult(
                        EnrollmentStatus.ENROLLED,
                        "Enrollment successful"
                );
            }

            WaitlistEntry entry = new WaitlistEntry(
                    courseId,
                    learnerId,
                    nextSequenceNumber++,
                    Instant.now()
            );

            repository.addToWaitlist(entry);

            return new EnrollmentResult(
                    EnrollmentStatus.WAITLISTED,
                    "Course is full. Learner added to waitlist"
            );

        } finally {
            lock.unlock();
        }
    }

    public DropResult drop(String courseId, String learnerId) {
        lock.lock();

        try {
            Optional<CourseOffering> course =
                    repository.findCourse(courseId);

            if (course.isEmpty()) {
                return new DropResult(
                        DropStatus.COURSE_NOT_FOUND,
                        "Course not found",
                        Optional.empty()
                );
            }

            if (repository.findLearner(learnerId).isEmpty()) {
                return new DropResult(
                        DropStatus.LEARNER_NOT_FOUND,
                        "Learner not found",
                        Optional.empty()
                );
            }

            if (repository.findEnrollment(learnerId).isEmpty()) {
                return new DropResult(
                        DropStatus.NOT_ENROLLED,
                        "Learner is not enrolled",
                        Optional.empty()
                );
            }

            repository.removeEnrollment(learnerId);

            Optional<String> promotedLearnerId =
                    promoteNextEligibleLearner(course.get());

            return new DropResult(
                    DropStatus.DROPPED,
                    "Enrollment dropped successfully",
                    promotedLearnerId
            );

        } finally {
            lock.unlock();
        }
    }

    private Optional<String> promoteNextEligibleLearner(
            CourseOffering course
    ) {
        return repository.findAllWaitlistEntries()
                .stream()
                .sorted(Comparator.comparingLong(
                        WaitlistEntry::sequenceNumber
                ))
                .filter(entry -> {
                    Optional<Learner> learner =
                            repository.findLearner(entry.learnerId());

                    return learner.isPresent()
                            && learner.get()
                            .hasCompletedPrerequisites(course);
                })
                .findFirst()
                .map(entry -> {
                    repository.removeFromWaitlist(entry.learnerId());

                    Enrollment enrollment = new Enrollment(
                            course.courseId(),
                            entry.learnerId(),
                            Instant.now()
                    );

                    repository.saveEnrollment(enrollment);

                    return entry.learnerId();
                });
    }
}
