package com.example.pack_ai_gen_photos.processing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import com.example.pack_ai_gen_photos.BaseTest;

class ProcessingControllerTest extends BaseTest {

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

    private Long createProject(Long userId, String name) throws Exception {
        String body = """
                { "name": "%s" }
                """.formatted(name);

        String response = mvc.perform(post("/projects")
                        .header("UserId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void shouldCalibrateAndPollStatus() throws Exception {
        Long userId = createUser("CalibUser");
        Long projectId = createProject(userId, "Calib Project");

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "fake image data".getBytes());

        String response = mvc.perform(multipart("/projects/" + projectId + "/calibration")
                        .file(file)
                        .param("prompt", "enhance portrait")
                        .header("UserId", userId))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("accepted"))
                .andExpect(jsonPath("$.jobId").isNumber())
                .andExpect(jsonPath("$.batchId").isNumber())
                .andExpect(jsonPath("$.pollUrl").isString())
                .andReturn().getResponse().getContentAsString();

        Long jobId = objectMapper.readTree(response).get("jobId").asLong();

        // Wait for async processing
        Thread.sleep(500);

        mvc.perform(get("/projects/" + projectId + "/jobs/" + jobId)
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.processedCount").value(1))
                .andExpect(jsonPath("$.successCount").value(1));
    }

    @Test
    void shouldProcessBatchAndPollStatus() throws Exception {
        Long userId = createUser("BatchUser");
        Long projectId = createProject(userId, "Batch Project");

        MockMultipartFile file1 = new MockMultipartFile(
                "files", "photo1.jpg", "image/jpeg", "data1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile(
                "files", "photo2.jpg", "image/jpeg", "data2".getBytes());

        String response = mvc.perform(multipart("/projects/" + projectId + "/process-batch")
                        .file(file1)
                        .file(file2)
                        .param("prompt", "stylize photos")
                        .param("mode", "sequential")
                        .header("UserId", userId))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.totalPhotos").value(2))
                .andExpect(jsonPath("$.jobId").isNumber())
                .andReturn().getResponse().getContentAsString();

        Long jobId = objectMapper.readTree(response).get("jobId").asLong();

        // Wait for async processing
        Thread.sleep(500);

        mvc.perform(get("/projects/" + projectId + "/jobs/" + jobId)
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.processedCount").value(2));
    }

    @Test
    void shouldRegeneratePhotos() throws Exception {
        Long userId = createUser("RegenUser");
        Long projectId = createProject(userId, "Regen Project");

        // First, upload via calibration to get original photo IDs
        MockMultipartFile file = new MockMultipartFile(
                "file", "original.jpg", "image/jpeg", "data".getBytes());

        String calibResponse = mvc.perform(multipart("/projects/" + projectId + "/calibration")
                        .file(file)
                        .param("prompt", "initial prompt")
                        .header("UserId", userId))
                .andReturn().getResponse().getContentAsString();

        Long originalPhotoId = objectMapper.readTree(calibResponse).get("originalPhotoId").asLong();

        // Wait for initial processing
        Thread.sleep(500);

        // Now regenerate
        String body = """
                {
                    "originalPhotoIds": [%d],
                    "prompt": "new improved prompt",
                    "mode": "sequential"
                }
                """.formatted(originalPhotoId);

        String regenResponse = mvc.perform(post("/projects/" + projectId + "/regenerate")
                        .header("UserId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("accepted"))
                .andExpect(jsonPath("$.totalPhotos").value(1))
                .andReturn().getResponse().getContentAsString();

        Long jobId = objectMapper.readTree(regenResponse).get("jobId").asLong();

        // Wait for async processing
        Thread.sleep(500);

        mvc.perform(get("/projects/" + projectId + "/jobs/" + jobId)
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"));
    }
}
