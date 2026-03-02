package com.example.pack_ai_gen_photos.processedphoto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.example.pack_ai_gen_photos.BaseTest;
import com.example.pack_ai_gen_photos.batch.BatchRepository;
import com.example.pack_ai_gen_photos.batch.Batch;
import com.example.pack_ai_gen_photos.originalphoto.OriginalPhoto;
import com.example.pack_ai_gen_photos.originalphoto.OriginalPhotoRepository;
import com.example.pack_ai_gen_photos.processingjob.ProcessingJob;
import com.example.pack_ai_gen_photos.processingjob.ProcessingJobRepository;

class ProcessedPhotoControllerTest extends BaseTest {

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private OriginalPhotoRepository originalPhotoRepository;

    @Autowired
    private ProcessingJobRepository processingJobRepository;

    @Autowired
    private ProcessedPhotoRepository processedPhotoRepository;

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

    private ProcessedPhoto createTestProcessedPhoto(Long userId, Long projectId, boolean success) {
        Batch batch = batchRepository.create(userId, "test-batch");
        OriginalPhoto original = originalPhotoRepository.create(
                batch.getId(), "test.jpg", "/fake/path.jpg", 1024L);
        ProcessingJob job = processingJobRepository.create(
                batch.getId(), "test prompt", "sequential", 1);
        return processedPhotoRepository.create(
                original.getId(), job.getId(), projectId,
                success ? "/fake/processed.jpg" : null,
                success ? "/fake/thumb.jpg" : null,
                success, success ? 2048L : null);
    }

    @Test
    void shouldListProcessedPhotos() throws Exception {
        Long userId = createUser("GalleryUser1");
        Long projectId = createProject(userId, "Gallery Project");

        createTestProcessedPhoto(userId, projectId, true);
        createTestProcessedPhoto(userId, projectId, true);
        createTestProcessedPhoto(userId, projectId, false);

        mvc.perform(get("/projects/" + projectId + "/processed-photos")
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void shouldFilterBySuccess() throws Exception {
        Long userId = createUser("GalleryUser2");
        Long projectId = createProject(userId, "Filter Project");

        createTestProcessedPhoto(userId, projectId, true);
        createTestProcessedPhoto(userId, projectId, false);

        mvc.perform(get("/projects/" + projectId + "/processed-photos")
                        .header("UserId", userId)
                        .param("success", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].success").value(true));
    }

    @Test
    void shouldGetProcessedPhotoById() throws Exception {
        Long userId = createUser("GalleryUser3");
        Long projectId = createProject(userId, "Detail Photo Project");

        ProcessedPhoto photo = createTestProcessedPhoto(userId, projectId, true);

        mvc.perform(get("/projects/" + projectId + "/processed-photos/" + photo.getId())
                        .header("UserId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(photo.getId()))
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void shouldDeleteProcessedPhoto() throws Exception {
        Long userId = createUser("GalleryUser4");
        Long projectId = createProject(userId, "Delete Photo Project");

        ProcessedPhoto photo = createTestProcessedPhoto(userId, projectId, true);

        mvc.perform(delete("/projects/" + projectId + "/processed-photos/" + photo.getId())
                        .header("UserId", userId))
                .andExpect(status().isNoContent());

        mvc.perform(get("/projects/" + projectId + "/processed-photos/" + photo.getId())
                        .header("UserId", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldPaginateProcessedPhotos() throws Exception {
        Long userId = createUser("GalleryUser5");
        Long projectId = createProject(userId, "Paginate Photo Project");

        for (int i = 0; i < 5; i++) {
            createTestProcessedPhoto(userId, projectId, true);
        }

        mvc.perform(get("/projects/" + projectId + "/processed-photos")
                        .header("UserId", userId)
                        .param("page", "1")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.page").value(1));
    }
}
