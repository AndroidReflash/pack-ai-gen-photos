package com.example.pack_ai_gen_photos.processedphoto;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.pack_ai_gen_photos.project.ProjectService;
import com.example.pack_ai_gen_photos.util.PageResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/projects/{projectId}/processed-photos")
@RequiredArgsConstructor
public class ProcessedPhotoController {

    private final ProcessedPhotoService processedPhotoService;
    private final ProjectService projectService;

    @GetMapping
    public PageResponse<ProcessedPhotoDTO> getAll(@RequestHeader("UserId") Long userId,
                                                   @PathVariable Long projectId,
                                                   @RequestParam(required = false) Boolean success,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "50") int limit) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return processedPhotoService.findByProjectId(projectId, success, page, limit);
    }

    @GetMapping("/{id}")
    public ProcessedPhotoDTO getById(@RequestHeader("UserId") Long userId,
                                      @PathVariable Long projectId,
                                      @PathVariable Long id) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return new ProcessedPhotoDTO(processedPhotoService.getById(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("UserId") Long userId,
                       @PathVariable Long projectId,
                       @PathVariable Long id) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        processedPhotoService.delete(id);
    }
}
