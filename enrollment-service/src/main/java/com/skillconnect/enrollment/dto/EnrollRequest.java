package com.skillconnect.enrollment.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollRequest(@NotNull(message = "Choose a course to enroll in") Long courseId) {
}
