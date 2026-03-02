package com.example.pack_ai_gen_photos.processing;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    public String saveOriginal(Long batchId, String filename, InputStream inputStream) {
        Path dir = Path.of(uploadDir, "originals", String.valueOf(batchId));
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save original file: " + filename, e);
        }
    }

    public String saveOriginal(Long batchId, MultipartFile file) {
        try {
            return saveOriginal(batchId, file.getOriginalFilename(), file.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file: " + file.getOriginalFilename(), e);
        }
    }

    public String saveProcessed(Long jobId, String filename) {
        Path dir = Path.of(uploadDir, "processed", String.valueOf(jobId));
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            Files.createFile(target);
            return target.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save processed file: " + filename, e);
        }
    }
}
