package com.example.pack_ai_gen_photos.processing;

import java.util.List;

import lombok.Data;

@Data
public class RegenerateRequest {
    private List<Long> originalPhotoIds;
    private String prompt;
    private String mode;
}
