package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.client.CourseClient;
import com.skillconnect.enrollment.client.CourseInfo;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.model.Enrollment;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollments;
    private final CourseClient courseClient;

    public EnrollmentService(EnrollmentRepository enrollments, CourseClient courseClient) {
        this.enrollments = enrollments;
        this.courseClient = courseClient;
    }

    public Enrollment enroll(Long studentId, Long courseId, String authorizationHeader) {
        CourseInfo course = courseClient.getCourse(courseId, authorizationHeader);
        if (enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already enrolled in this course");
        }
        Enrollment e = new Enrollment();
        e.setStudentId(studentId);
        e.setCourseId(courseId);
        e.setCourseTitle(course.title());
        e.setEnrollmentDate(LocalDateTime.now());
        e.setStatus("ENROLLED");
        return enrollments.save(e);
    }

    public List<Enrollment> findByStudent(Long studentId) {
        return enrollments.findByStudentIdOrderByEnrollmentDateDesc(studentId);
    }

    public boolean isEnrolled(Long studentId, Long courseId) {
        return enrollments.existsByStudentIdAndCourseId(studentId, courseId);
    }
}
