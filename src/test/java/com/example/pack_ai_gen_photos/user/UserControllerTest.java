package com.example.pack_ai_gen_photos.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.pack_ai_gen_photos.BaseTest;

class UserControllerTest extends BaseTest {

    @Test
    void shouldCreateUser() throws Exception {
        String body = """
                { "displayName": "Test User" }
                """;

        mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.displayName").value("Test User"));
    }

    @Test
    void shouldGetAllUsers() throws Exception {
        // create a user first
        String body = """
                { "displayName": "List User" }
                """;
        mvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldGetUserById() throws Exception {
        String body = """
                { "displayName": "GetById User" }
                """;

        String response = mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mvc.perform(get("/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("GetById User"));
    }

    @Test
    void shouldReturn404ForNonExistentUser() throws Exception {
        mvc.perform(get("/users/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteUser() throws Exception {
        String body = """
                { "displayName": "ToDelete User" }
                """;

        String response = mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mvc.perform(delete("/users/" + id))
                .andExpect(status().isOk());

        mvc.perform(get("/users/" + id))
                .andExpect(status().isNotFound());
    }
}
