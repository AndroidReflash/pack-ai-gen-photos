package com.example.pack_ai_gen_photos.project;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectDTO {

    private Long id;
    private Long userId;
    private String name;
    private String description;
    private String[] tags;

    public ProjectDTO(Project project) {
        this.id = project.getId();
        this.userId = project.getUserId();
        this.name = project.getName();
        this.description = project.getDescription();
        this.tags = project.getTags();
    }
}
