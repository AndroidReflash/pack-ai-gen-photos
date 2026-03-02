package com.example.pack_ai_gen_photos.project;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class Project {

    private Long id;
    private Long userId;
    private String name;
    private String description;
    private String[] tags;
    private Boolean deleted;
}
