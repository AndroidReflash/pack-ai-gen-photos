package com.example.pack_ai_gen_photos.processing;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ProcessingResponse {

    private String status;
    private Long jobId;
    private Long batchId;
    private Long originalPhotoId;
    private Integer totalPhotos;
    private String pollUrl;
    private String message;
}
