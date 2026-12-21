package com.example.itjobportal.controller;

import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ResumeDTO;
import com.example.itjobportal.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/recruiter/resumes")
public class RecruiterResumeController {

    private final ResumeService resumeService;

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadCv(@PathVariable Long id) {
        ResumeService.CvDownloadResult cvFile = resumeService.downloadCvAndMarkReviewing(id);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(cvFile.fileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentLength(cvFile.content().length)
                .body(cvFile.content());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ResumeDTO> updateStatus(@PathVariable Long id,
            @RequestParam("status") String status) {

        ResumeDTO updatedResume = resumeService.updateResumeStatus(id, status);
        return ResponseEntity.status(HttpStatus.OK).body(updatedResume);
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<PageResponse<ResumeDTO>> findAllByJobId(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        PageResponse<ResumeDTO> resumes = resumeService.getAllByJobId(jobId, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(resumes);
    }
}
