package com.example.pack_ai_gen_photos.processingjob;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProcessingJobDTO {

    private Long id;
    private String status;
    private Integer totalPhotos;
    private Integer processedCount;
    private Integer successCount;
    private String errorMessage;
    private List<Long> processedPhotoIds;

    public ProcessingJobDTO(ProcessingJob job, int processedCount, int successCount, List<Long> processedPhotoIds) {
        this.id = job.getId();
        this.status = job.getStatus();
        this.totalPhotos = job.getTotalPhotos();
        this.processedCount = processedCount;
        this.successCount = successCount;
        this.errorMessage = job.getErrorMessage();
        this.processedPhotoIds = processedPhotoIds;
    }
}
