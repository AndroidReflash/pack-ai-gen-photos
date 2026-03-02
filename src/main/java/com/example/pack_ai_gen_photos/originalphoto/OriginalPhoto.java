package com.example.pack_ai_gen_photos.originalphoto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class OriginalPhoto {

    private Long id;
    private Long batchId;
    private String filename;
    private String filePath;
    private Long size;
}
