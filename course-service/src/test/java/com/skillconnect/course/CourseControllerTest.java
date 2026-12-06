package com.skillconnect.course;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillconnect.course.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerTest {

    private static final String COURSE_JSON = """
            {"title":"%s","category":"%s","description":"Learn it well","duration":"4 weeks","trainer":"Anita Rao","fee":2500}""";

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwtUtil;
    @Autowired ObjectMapper mapper;

    private String adminToken() {
        return "Bearer " + jwtUtil.generate(1L, "admin@test.com", "Admin", "ADMIN");
    }

    private String studentToken() {
        return "Bearer " + jwtUtil.generate(2L, "student@test.com", "Student", "STUDENT");
    }

    private long createCourse(String title, String category) throws Exception {
        String body = mvc.perform(post("/api/courses").header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(COURSE_JSON.formatted(title, category)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asLong();
    }

    @Test
    void adminCanCreateAndRetrieveCourse() throws Exception {
        long id = createCourse("Core Java", "Programming");

        mvc.perform(get("/api/courses/" + id).header("Authorization", studentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Core Java"))
                .andExpect(jsonPath("$.trainer").value("Anita Rao"));
    }

    @Test
    void studentCannotCreateCourse() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", studentToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(COURSE_JSON.formatted("Sneaky", "Hacking")))
                .andExpect(status().isForbidden());
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/courses")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidCourseReturnsFieldErrors() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"category\":\"X\",\"description\":\"d\",\"duration\":\"1w\",\"trainer\":\"T\",\"fee\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.fee").exists());
    }

    @Test
    void searchMatchesTitleAndCategory() throws Exception {
        createCourse("Kubernetes Basics", "DevOps");
        mvc.perform(get("/api/courses").param("search", "devops").header("Authorization", studentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Kubernetes Basics"));
    }

    @Test
    void adminCanUpdateAndDeleteCourse() throws Exception {
        long id = createCourse("Old Title", "General");

        mvc.perform(put("/api/courses/" + id).header("Authorization", adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(COURSE_JSON.formatted("New Title", "General")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"));

        mvc.perform(delete("/api/courses/" + id).header("Authorization", adminToken()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/courses/" + id).header("Authorization", adminToken()))
                .andExpect(status().isNotFound());
    }
}
