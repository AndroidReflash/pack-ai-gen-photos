package com.example.pack_ai_gen_photos.processedphoto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProcessedPhotoDTO {

    private Long id;
    private Long originalPhotoId;
    private Long jobId;
    private Long projectId;
    private String processedFilePath;
    private String thumbnailFilePath;
    private Boolean success;
    private Long size;

    public ProcessedPhotoDTO(ProcessedPhoto photo) {
        this.id = photo.getId();
        this.originalPhotoId = photo.getOriginalPhotoId();
        this.jobId = photo.getJobId();
        this.projectId = photo.getProjectId();
        this.processedFilePath = photo.getProcessedFilePath();
        this.thumbnailFilePath = photo.getThumbnailFilePath();
        this.success = photo.getSuccess();
        this.size = photo.getSize();
    }
}
