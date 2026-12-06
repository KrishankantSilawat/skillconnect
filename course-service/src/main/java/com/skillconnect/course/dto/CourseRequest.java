package com.skillconnect.course.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Enter a course title")
        @Size(max = 150, message = "Title can be at most 150 characters")
        String title,

        @NotBlank(message = "Enter a category")
        @Size(max = 80, message = "Category can be at most 80 characters")
        String category,

        @NotBlank(message = "Enter a description")
        @Size(max = 2000, message = "Description can be at most 2000 characters")
        String description,

        @NotBlank(message = "Enter the duration, for example 6 weeks")
        @Size(max = 50, message = "Duration can be at most 50 characters")
        String duration,

        @NotBlank(message = "Enter the trainer's name")
        @Size(max = 100, message = "Trainer can be at most 100 characters")
        String trainer,

        @NotNull(message = "Enter the fee")
        @DecimalMin(value = "0.0", message = "Fee cannot be negative")
        BigDecimal fee) {
}
