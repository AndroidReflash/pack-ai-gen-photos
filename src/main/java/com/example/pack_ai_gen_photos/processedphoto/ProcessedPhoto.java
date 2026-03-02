package com.example.pack_ai_gen_photos.processedphoto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProcessedPhoto {

    private Long id;
    private Long originalPhotoId;
    private Long jobId;
    private Long projectId;
    private String processedFilePath;
    private String thumbnailFilePath;
    private Boolean success;
    private Long size;
}
