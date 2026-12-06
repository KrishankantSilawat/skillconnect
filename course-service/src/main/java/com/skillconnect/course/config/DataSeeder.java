package com.skillconnect.course.config;

import com.skillconnect.course.model.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Adds a few sample courses when the table is empty, so the app has something to show. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final CourseRepository courses;

    public DataSeeder(CourseRepository courses) {
        this.courses = courses;
    }

    @Override
    public void run(String... args) {
        if (courses.count() > 0) {
            return;
        }
        add("Java Fundamentals", "Programming", "Syntax, OOP, collections and exceptions with hands-on exercises.", "6 weeks", "Anita Rao", "4999");
        add("Spring Boot Microservices", "Backend", "Build REST APIs with Spring Boot, JPA and service-to-service calls.", "8 weeks", "Vikram Shah", "7999");
        add("React for Beginners", "Frontend", "Components, state, routing and API calls by building a small app.", "5 weeks", "Neha Kulkarni", "5499");
        add("SQL and Database Design", "Database", "Joins, indexes, normalisation and schema design on MySQL.", "4 weeks", "Rahul Verma", "3999");
        add("Git and Team Workflow", "Tools", "Branching, pull requests and resolving merge conflicts.", "2 weeks", "Sana Qureshi", "1999");
        add("Communication Skills for Interviews", "Soft Skills", "Structure your answers, present projects and handle HR rounds.", "3 weeks", "Dev Malhotra", "0");
    }

    private void add(String title, String category, String description, String duration, String trainer, String fee) {
        Course c = new Course();
        c.setTitle(title);
        c.setCategory(category);
        c.setDescription(description);
        c.setDuration(duration);
        c.setTrainer(trainer);
        c.setFee(new BigDecimal(fee));
        courses.save(c);
    }
}
