
package com.assessment.repository;

import com.assessment.model.CourseOffering;
import com.assessment.model.Enrollment;
import com.assessment.model.Learner;
import com.assessment.model.WaitlistEntry;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class CourseRegistrationRepository {

    private final Map<String, CourseOffering> courses = new HashMap<>();

    private final Map<String, Learner> learners = new HashMap<>();

    private final Map<String, Enrollment> enrollments = new HashMap<>();

    private final List<WaitlistEntry> waitlist = new ArrayList<>();

    // Course operations

    public void saveCourse(CourseOffering course) {
        courses.put(course.courseId(), course);
    }

    public Optional<CourseOffering> findCourse(String courseId) {
        return Optional.ofNullable(courses.get(courseId));
    }

    // Learner operations

    public void saveLearner(Learner learner) {
        learners.put(learner.learnerId(), learner);
    }

    public Optional<Learner> findLearner(String learnerId) {
        return Optional.ofNullable(learners.get(learnerId));
    }

    // Enrollment operations

    public void saveEnrollment(Enrollment enrollment) {
        enrollments.put(enrollment.learnerId(), enrollment);
    }

    public Optional<Enrollment> findEnrollment(String learnerId) {
        return Optional.ofNullable(enrollments.get(learnerId));
    }

    public void removeEnrollment(String learnerId) {
        enrollments.remove(learnerId);
    }

    public int countEnrollments() {
        return enrollments.size();
    }

    // Waitlist operations

    public void addToWaitlist(WaitlistEntry entry) {
        waitlist.add(entry);
    }

    public List<WaitlistEntry> findAllWaitlistEntries() {
        return new ArrayList<>(waitlist);
    }

    public void removeFromWaitlist(String learnerId) {
        waitlist.removeIf(
                entry -> entry.learnerId().equals(learnerId)
        );
    }

    public boolean isWaitlisted(String learnerId) {
        return waitlist.stream()
                .anyMatch(entry -> entry.learnerId().equals(learnerId));
    }
}
