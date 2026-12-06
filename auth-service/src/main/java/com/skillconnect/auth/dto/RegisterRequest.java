package com.skillconnect.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Enter your name")
        @Size(min = 2, max = 100, message = "Name must be 2 to 100 characters")
        String name,

        @NotBlank(message = "Enter your email")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Enter a password")
        @Size(min = 6, max = 72, message = "Password must be 6 to 72 characters")
        String password) {
}
