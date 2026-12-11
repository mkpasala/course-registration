package com.assessment.config;

import com.assessment.model.CourseOffering;
import com.assessment.model.Learner;
import com.assessment.repository.CourseRegistrationRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
public class DemoDataConfig {

    @Bean
    CommandLineRunner loadDemoData(
            CourseRegistrationRepository repository) {

        return args -> {

            // Create one course offering
            CourseOffering course = new CourseOffering(
                    "JAVA-ADV",
                    "Advanced Java Programming",
                    1,
                    Set.of("JAVA-BASIC")
            );

            repository.saveCourse(course);

            // Create sample learners
            repository.saveLearner(new Learner(
                    "L001",
                    "Learner One",
                    Set.of("JAVA-BASIC")
            ));

            repository.saveLearner(new Learner(
                    "L002",
                    "Learner Two",
                    Set.of("JAVA-BASIC")
            ));

            repository.saveLearner(new Learner(
                    "L003",
                    "Learner Three",
                    Set.of("JAVA-BASIC")
            ));

            repository.saveLearner(new Learner(
                    "L004",
                    "Learner Four",
                    Set.of("JAVA-INTRO")
            ));
        };
    }
}