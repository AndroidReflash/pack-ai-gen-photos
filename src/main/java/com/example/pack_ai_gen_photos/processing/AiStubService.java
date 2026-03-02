package com.example.pack_ai_gen_photos.processing;

import org.springframework.stereotype.Service;

@Service
public class AiStubService {

    public String processImage(String inputFilePath, String prompt) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "processed_" + System.currentTimeMillis() + ".jpg";
    }
}
