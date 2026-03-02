package com.example.pack_ai_gen_photos.processedphoto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pack_ai_gen_photos.exception.EntityNotFoundException;
import com.example.pack_ai_gen_photos.util.PageResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcessedPhotoService {

    private final ProcessedPhotoRepository processedPhotoRepository;

    public PageResponse<ProcessedPhotoDTO> findByProjectId(Long projectId, Boolean success, int page, int limit) {
        int offset = (page - 1) * limit;
        var photos = processedPhotoRepository.findByProjectId(projectId, success, offset, limit);
        long total = processedPhotoRepository.countByProjectId(projectId, success);

        var items = photos.stream().map(ProcessedPhotoDTO::new).toList();
        return new PageResponse<>(items, total, page, limit);
    }

    public ProcessedPhoto getById(Long id) {
        return processedPhotoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Processed photo with id " + id + " not found"
                ));
    }

    public void delete(Long id) {
        getById(id);
        processedPhotoRepository.delete(id);
    }
}
