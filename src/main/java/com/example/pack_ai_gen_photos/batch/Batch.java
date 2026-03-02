package com.example.pack_ai_gen_photos.batch;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class Batch {

    private Long id;
    private Long userId;
    private String name;
    private Boolean deleted;
}
