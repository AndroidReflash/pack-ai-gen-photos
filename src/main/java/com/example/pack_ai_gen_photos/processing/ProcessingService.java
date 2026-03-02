package com.example.pack_ai_gen_photos.processing;

import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.pack_ai_gen_photos.batch.Batch;
import com.example.pack_ai_gen_photos.batch.BatchRepository;
import com.example.pack_ai_gen_photos.originalphoto.OriginalPhoto;
import com.example.pack_ai_gen_photos.originalphoto.OriginalPhotoRepository;
import com.example.pack_ai_gen_photos.processedphoto.ProcessedPhotoRepository;
import com.example.pack_ai_gen_photos.processingjob.ProcessingJob;
import com.example.pack_ai_gen_photos.processingjob.ProcessingJobRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessingService {

    private final BatchRepository batchRepository;
    private final OriginalPhotoRepository originalPhotoRepository;
    private final ProcessingJobRepository processingJobRepository;
    private final ProcessedPhotoRepository processedPhotoRepository;
    private final FileStorageService fileStorageService;
    private final AiStubService aiStubService;

    public ProcessingResponse calibrate(Long userId, Long projectId, MultipartFile file, String prompt) {
        Batch batch = batchRepository.create(userId, "calibration");

        String filePath = fileStorageService.saveOriginal(batch.getId(), file);
        OriginalPhoto original = originalPhotoRepository.create(
                batch.getId(), file.getOriginalFilename(), filePath, file.getSize());

        ProcessingJob job = processingJobRepository.create(batch.getId(), prompt, "sequential", 1);

        processAsync(job.getId(), List.of(original), projectId);

        return new ProcessingResponse()
                .setStatus("accepted")
                .setJobId(job.getId())
                .setOriginalPhotoId(original.getId())
                .setBatchId(batch.getId())
                .setPollUrl("/projects/" + projectId + "/jobs/" + job.getId())
                .setMessage("Processing started (~15-60 sec)");
    }

    public ProcessingResponse processBatch(Long userId, Long projectId,
                                            List<MultipartFile> files, String prompt, String mode) {
        Batch batch = batchRepository.create(userId, "batch-" + System.currentTimeMillis());

        List<OriginalPhoto> originals = files.stream().map(file -> {
            String filePath = fileStorageService.saveOriginal(batch.getId(), file);
            return originalPhotoRepository.create(
                    batch.getId(), file.getOriginalFilename(), filePath, file.getSize());
        }).toList();

        ProcessingJob job = processingJobRepository.create(batch.getId(), prompt, mode, originals.size());

        processAsync(job.getId(), originals, projectId);

        return new ProcessingResponse()
                .setStatus("accepted")
                .setBatchId(batch.getId())
                .setJobId(job.getId())
                .setTotalPhotos(originals.size())
                .setPollUrl("/projects/" + projectId + "/jobs/" + job.getId())
                .setMessage("Batch processing started");
    }

    public ProcessingResponse regenerate(Long userId, Long projectId,
                                          List<Long> originalPhotoIds, String prompt, String mode) {
        List<OriginalPhoto> originals = originalPhotoRepository.findByIds(originalPhotoIds);
        if (originals.isEmpty()) {
            throw new IllegalArgumentException("No original photos found for given IDs");
        }

        ProcessingJob job = processingJobRepository.create(null, prompt, mode, originals.size());

        processAsync(job.getId(), originals, projectId);

        return new ProcessingResponse()
                .setStatus("accepted")
                .setJobId(job.getId())
                .setTotalPhotos(originals.size())
                .setPollUrl("/projects/" + projectId + "/jobs/" + job.getId())
                .setMessage("Regeneration started for " + originals.size() + " photos");
    }

    @Async("processingExecutor")
    public void processAsync(Long jobId, List<OriginalPhoto> photos, Long projectId) {
        processingJobRepository.updateStatus(jobId, "running", null);

        int successCount = 0;
        int failCount = 0;

        for (OriginalPhoto photo : photos) {
            try {
                String resultFilename = aiStubService.processImage(photo.getFilePath(), "");
                String processedPath = fileStorageService.saveProcessed(jobId, resultFilename);
                String thumbnailPath = processedPath;

                processedPhotoRepository.create(
                        photo.getId(), jobId, projectId,
                        processedPath, thumbnailPath, true, 1024L);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to process photo {}: {}", photo.getId(), e.getMessage());
                processedPhotoRepository.create(
                        photo.getId(), jobId, projectId,
                        null, null, false, null);
                failCount++;
            }
        }

        String finalStatus;
        if (failCount == 0) {
            finalStatus = "completed";
        } else if (successCount == 0) {
            finalStatus = "failed";
        } else {
            finalStatus = "partial";
        }

        processingJobRepository.updateStatus(jobId, finalStatus, null);
    }
}
