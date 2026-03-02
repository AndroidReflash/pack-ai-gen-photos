package com.example.pack_ai_gen_photos.processing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.pack_ai_gen_photos.processingjob.ProcessingJobDTO;
import com.example.pack_ai_gen_photos.processingjob.ProcessingJobService;
import com.example.pack_ai_gen_photos.project.ProjectService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/projects/{projectId}")
@RequiredArgsConstructor
public class ProcessingController {

    private final ProcessingService processingService;
    private final ProcessingJobService processingJobService;
    private final ProjectService projectService;

    @PostMapping("/calibration")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ProcessingResponse calibrate(@RequestHeader("UserId") Long userId,
                                         @PathVariable Long projectId,
                                         @RequestParam("file") MultipartFile file,
                                         @RequestParam("prompt") String prompt) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return processingService.calibrate(userId, projectId, file, prompt);
    }

    @PostMapping("/process-batch")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ProcessingResponse processBatch(@RequestHeader("UserId") Long userId,
                                            @PathVariable Long projectId,
                                            @RequestParam("files") List<MultipartFile> files,
                                            @RequestParam("prompt") String prompt,
                                            @RequestParam("mode") String mode) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return processingService.processBatch(userId, projectId, files, prompt, mode);
    }

    @PostMapping("/regenerate")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ProcessingResponse regenerate(@RequestHeader("UserId") Long userId,
                                          @PathVariable Long projectId,
                                          @RequestBody RegenerateRequest request) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return processingService.regenerate(userId, projectId,
                request.getOriginalPhotoIds(), request.getPrompt(), request.getMode());
    }

    @GetMapping("/jobs/{jobId}")
    public ProcessingJobDTO getJobStatus(@RequestHeader("UserId") Long userId,
                                          @PathVariable Long projectId,
                                          @PathVariable Long jobId) {
        projectService.getByIdAndCheckOwner(projectId, userId);
        return processingJobService.getJobStatus(jobId);
    }
}
