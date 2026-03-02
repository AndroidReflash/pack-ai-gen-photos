package com.example.pack_ai_gen_photos.project;

import java.util.List;

import lombok.Data;

@Data
public class ProjectRequest {
    private String name;
    private String description;
    private List<String> tags;
}
