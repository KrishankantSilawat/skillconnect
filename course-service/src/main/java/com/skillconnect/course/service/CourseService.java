package com.skillconnect.course.service;

import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.exception.ApiException;
import com.skillconnect.course.model.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courses;

    public CourseService(CourseRepository courses) {
        this.courses = courses;
    }

    public List<Course> findAll(String search) {
        if (search == null || search.isBlank()) {
            return courses.findAllByOrderByIdDesc();
        }
        return courses.search(search.trim());
    }

    public Course findById(Long id) {
        return courses.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course " + id + " was not found"));
    }

    public Course create(CourseRequest request) {
        return courses.save(apply(new Course(), request));
    }

    public Course update(Long id, CourseRequest request) {
        return courses.save(apply(findById(id), request));
    }

    public void delete(Long id) {
        courses.delete(findById(id));
    }

    private Course apply(Course course, CourseRequest r) {
        course.setTitle(r.title().trim());
        course.setCategory(r.category().trim());
        course.setDescription(r.description().trim());
        course.setDuration(r.duration().trim());
        course.setTrainer(r.trainer().trim());
        course.setFee(r.fee());
        return course;
    }
}
