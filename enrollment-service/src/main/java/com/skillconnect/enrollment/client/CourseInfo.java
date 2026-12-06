package com.skillconnect.enrollment.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CourseInfo(Long id, String title) {
}
