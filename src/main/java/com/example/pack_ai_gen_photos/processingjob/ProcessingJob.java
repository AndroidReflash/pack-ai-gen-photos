package com.example.pack_ai_gen_photos.processingjob;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProcessingJob {

    private Long id;
    private Long batchId;
    private String promptSnapshot;
    private String mode;
    private Integer totalPhotos;
    private String status;
    private String errorMessage;
}
