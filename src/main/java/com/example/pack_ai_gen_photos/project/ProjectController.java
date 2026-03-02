package com.example.pack_ai_gen_photos.project;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.pack_ai_gen_photos.util.PageResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ProjectDTO create(@RequestHeader("UserId") Long userId,
                             @RequestBody ProjectRequest request) {
        String[] tags = request.getTags() != null
                ? request.getTags().toArray(new String[0])
                : null;
        Project project = projectService.create(userId, request.getName(), request.getDescription(), tags);
        return new ProjectDTO(project);
    }

    @GetMapping
    public PageResponse<ProjectDTO> getAll(@RequestHeader("UserId") Long userId,
                                           @RequestParam(required = false) String search,
                                           @RequestParam(required = false) String tags,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "20") int limit) {
        String[] tagsArray = tags != null && !tags.isBlank()
                ? tags.split(",")
                : null;
        return projectService.findByUserId(userId, search, tagsArray, page, limit);
    }

    @GetMapping("/{id}")
    public ProjectDTO getById(@RequestHeader("UserId") Long userId,
                              @PathVariable Long id) {
        return new ProjectDTO(projectService.getByIdAndCheckOwner(id, userId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("UserId") Long userId,
                       @PathVariable Long id) {
        projectService.softDelete(id, userId);
    }
}
