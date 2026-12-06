package com.skillconnect.enrollment.client;

import com.skillconnect.enrollment.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Calls the Course Service over REST to confirm a course exists. */
@Component
public class CourseClient {

    private final RestClient restClient;

    public CourseClient(@Value("${course.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public CourseInfo getCourse(Long courseId, String authorizationHeader) {
        try {
            return restClient.get()
                    .uri("/api/courses/{id}", courseId)
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(CourseInfo.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Course " + courseId + " was not found");
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The course service is not reachable right now. Try again in a moment");
        }
    }
}
