package com.example.pack_ai_gen_photos.project;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.pack_ai_gen_photos.BaseTest;

class ProjectControllerTest extends BaseTest {

    private Long createUser(String name) throws Exception {
        String body = """
                { "displayName": "%s" }
                """.formatted(name);

        String response = mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void shouldCreateProject() throws Exception {
        Long userId = createUser("ProjUser1");

        String body = """
                { "name": "My Project", "description": "Test desc", "tags": ["portrait", "studio"] }
                """;

        mvc.perform(post("/projects")
                        .header("UserId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("My Project"))
                .andExpect(jsonPath("$.tags[0]").value("portrait"));
    }

    @Test
    void shouldGetProjectById() throws Exception {
        Long userId = createUser("ProjUser2");

        String body = """
                { "name": "Detail Project", "description": "Desc" }
                """;

        String response = mvc.perform(post("/projects")
                        .header("UserId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn().getResponse().getContentAsString();

        Long projectId = objectMapper.readTree(response).get("id").asLong();

        mvc.perform(get("/projects/" + projectId)
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Detail Project"));
    }

    @Test
    void shouldListProjectsWithPagination() throws Exception {
        Long userId = createUser("ProjUser3");

        for (int i = 0; i < 3; i++) {
            String body = """
                    { "name": "Project %d", "description": "Desc %d" }
                    """.formatted(i, i);
            mvc.perform(post("/projects")
                    .header("UserId", userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body));
        }

        mvc.perform(get("/projects")
                        .header("UserId", userId)
                        .param("page", "1")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.limit").value(2));
    }

    @Test
    void shouldSearchProjects() throws Exception {
        Long userId = createUser("ProjUser4");

        mvc.perform(post("/projects")
                .header("UserId", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Wedding Shoot", "description": "Beautiful ceremony" }
                        """));

        mvc.perform(post("/projects")
                .header("UserId", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Portrait Session", "description": "Studio work" }
                        """));

        mvc.perform(get("/projects")
                        .header("UserId", userId)
                        .param("search", "wedding"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Wedding Shoot"));
    }

    @Test
    void shouldFilterByTags() throws Exception {
        Long userId = createUser("ProjUser5");

        mvc.perform(post("/projects")
                .header("UserId", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Tagged Project", "tags": ["portrait", "outdoor"] }
                        """));

        mvc.perform(post("/projects")
                .header("UserId", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "Other Project", "tags": ["landscape"] }
                        """));

        mvc.perform(get("/projects")
                        .header("UserId", userId)
                        .param("tags", "portrait"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Tagged Project"));
    }

    @Test
    void shouldSoftDeleteProject() throws Exception {
        Long userId = createUser("ProjUser6");

        String response = mvc.perform(post("/projects")
                        .header("UserId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "ToDelete" }
                                """))
                .andReturn().getResponse().getContentAsString();

        Long projectId = objectMapper.readTree(response).get("id").asLong();

        mvc.perform(delete("/projects/" + projectId)
                        .header("UserId", userId))
                .andExpect(status().isNoContent());

        mvc.perform(get("/projects/" + projectId)
                        .header("UserId", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403ForOtherUsersProject() throws Exception {
        Long userId1 = createUser("Owner");
        Long userId2 = createUser("Stranger");

        String response = mvc.perform(post("/projects")
                        .header("UserId", userId1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Private Project" }
                                """))
                .andReturn().getResponse().getContentAsString();

        Long projectId = objectMapper.readTree(response).get("id").asLong();

        mvc.perform(get("/projects/" + projectId)
                        .header("UserId", userId2))
                .andExpect(status().isForbidden());
    }
}
