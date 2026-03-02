package com.example.pack_ai_gen_photos.processingjob;

import org.springframework.stereotype.Service;

import com.example.pack_ai_gen_photos.exception.EntityNotFoundException;
import com.example.pack_ai_gen_photos.processedphoto.ProcessedPhotoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProcessingJobService {

    private final ProcessingJobRepository processingJobRepository;
    private final ProcessedPhotoRepository processedPhotoRepository;

    public ProcessingJobDTO getJobStatus(Long jobId) {
        ProcessingJob job = processingJobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Job with id " + jobId + " not found"
                ));

        int processedCount = processedPhotoRepository.countByJobId(jobId);
        int successCount = processedPhotoRepository.countByJobIdAndSuccess(jobId, true);
        var processedPhotoIds = processedPhotoRepository.findIdsByJobId(jobId);

        return new ProcessingJobDTO(job, processedCount, successCount, processedPhotoIds);
    }
}
