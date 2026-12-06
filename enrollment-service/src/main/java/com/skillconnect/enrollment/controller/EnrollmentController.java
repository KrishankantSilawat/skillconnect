package com.skillconnect.enrollment.controller;

import com.skillconnect.enrollment.dto.EnrollRequest;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.model.Enrollment;
import com.skillconnect.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    /** The student is taken from the login token, never from the request body. */
    @PostMapping
    public ResponseEntity<Enrollment> enroll(@Valid @RequestBody EnrollRequest body,
                                             @RequestAttribute("userId") Long userId,
                                             @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.enroll(userId, body.courseId(), authorization));
    }

    @GetMapping("/student/{studentId}")
    public List<Enrollment> byStudent(@PathVariable Long studentId,
                                      @RequestAttribute("userId") Long userId,
                                      @RequestAttribute("role") String role) {
        checkAccess(studentId, userId, role);
        return service.findByStudent(studentId);
    }

    @GetMapping("/student/{studentId}/course/{courseId}")
    public Map<String, Boolean> isEnrolled(@PathVariable Long studentId, @PathVariable Long courseId,
                                           @RequestAttribute("userId") Long userId,
                                           @RequestAttribute("role") String role) {
        checkAccess(studentId, userId, role);
        return Map.of("enrolled", service.isEnrolled(studentId, courseId));
    }

    private void checkAccess(Long studentId, Long userId, String role) {
        if (!"ADMIN".equals(role) && !studentId.equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own enrollments");
        }
    }
}
