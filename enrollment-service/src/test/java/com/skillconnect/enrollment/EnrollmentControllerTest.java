package com.skillconnect.enrollment;

import com.skillconnect.enrollment.client.CourseClient;
import com.skillconnect.enrollment.client.CourseInfo;
import com.skillconnect.enrollment.exception.ApiException;
import com.skillconnect.enrollment.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EnrollmentControllerTest {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwtUtil;
    @MockBean CourseClient courseClient;

    @BeforeEach
    void stubCourseService() {
        when(courseClient.getCourse(anyLong(), anyString()))
                .thenAnswer(inv -> new CourseInfo(inv.getArgument(0), "Course " + inv.getArgument(0)));
        when(courseClient.getCourse(eq(999L), anyString()))
                .thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Course 999 was not found"));
    }

    private String token(long userId, String role) {
        return "Bearer " + jwtUtil.generate(userId, "u" + userId + "@test.com", "User " + userId, role);
    }

    private void enroll(long userId, long courseId) throws Exception {
        mvc.perform(post("/api/enrollments").header("Authorization", token(userId, "STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isCreated());
    }

    @Test
    void studentCanEnrollInExistingCourse() throws Exception {
        mvc.perform(post("/api/enrollments").header("Authorization", token(10, "STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(10))
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.courseTitle").value("Course 1"));
    }

    @Test
    void enrollingTwiceInSameCourseIsRejected() throws Exception {
        enroll(11, 2);
        mvc.perform(post("/api/enrollments").header("Authorization", token(11, "STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":2}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You are already enrolled in this course"));
    }

    @Test
    void enrollingInUnknownCourseReturnsNotFound() throws Exception {
        mvc.perform(post("/api/enrollments").header("Authorization", token(12, "STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentSeesOwnEnrollmentsAndEnrolledFlag() throws Exception {
        enroll(13, 3);
        mvc.perform(get("/api/enrollments/student/13").header("Authorization", token(13, "STUDENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(3));
        mvc.perform(get("/api/enrollments/student/13/course/3").header("Authorization", token(13, "STUDENT")))
                .andExpect(jsonPath("$.enrolled").value(true));
        mvc.perform(get("/api/enrollments/student/13/course/4").header("Authorization", token(13, "STUDENT")))
                .andExpect(jsonPath("$.enrolled").value(false));
    }

    @Test
    void studentCannotViewAnotherStudentsEnrollments() throws Exception {
        mvc.perform(get("/api/enrollments/student/99").header("Authorization", token(14, "STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/enrollments/student/1")).andExpect(status().isUnauthorized());
    }
}
