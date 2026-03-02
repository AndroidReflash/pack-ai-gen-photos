package com.example.pack_ai_gen_photos.project;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pack_ai_gen_photos.exception.EntityNotFoundException;
import com.example.pack_ai_gen_photos.util.PageResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    public Project create(Long userId, String name, String description, String[] tags) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name is required");
        }
        return projectRepository.create(userId, name, description, tags);
    }

    public Project getById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Project with id " + id + " not found"
                ));
    }

    public Project getByIdAndCheckOwner(Long id, Long userId) {
        Project project = getById(id);
        if (!project.getUserId().equals(userId)) {
            throw new IllegalStateException("Project does not belong to this user");
        }
        return project;
    }

    public PageResponse<ProjectDTO> findByUserId(Long userId, String search, String[] tags, int page, int limit) {
        int offset = (page - 1) * limit;
        var projects = projectRepository.findByUserId(userId, search, tags, offset, limit);
        long total = projectRepository.countByUserId(userId, search, tags);

        var items = projects.stream().map(ProjectDTO::new).toList();
        return new PageResponse<>(items, total, page, limit);
    }

    public void softDelete(Long id, Long userId) {
        getByIdAndCheckOwner(id, userId);
        projectRepository.softDelete(id);
    }
}
