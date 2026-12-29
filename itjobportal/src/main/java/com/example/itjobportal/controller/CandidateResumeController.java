package com.example.itjobportal.controller;


import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ResumeDTO;
import com.example.itjobportal.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/candidate/resumes")
public class CandidateResumeController {

    private final ResumeService resumeService;

    @PostMapping(value = "/apply/jobs/{jobId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeDTO> applyJobWithPdf(
            @PathVariable Long jobId,
            @RequestParam("file") MultipartFile file) {
        ResumeDTO createdResume = resumeService.createResumeWithPdf(file, jobId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdResume);
    }

    @PostMapping(value = "/apply/jobs/{jobId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResumeDTO> applyJob(
            @PathVariable Long jobId,
            @RequestBody ResumeDTO resumeDTO) {

        ResumeDTO createdResume = resumeService.createResume(resumeDTO, jobId);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdResume);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResumeDTO> findById(@PathVariable Long id){
        ResumeDTO resume = resumeService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(resume);
    }

    @PutMapping("/{id}/withdraw")
    public ResponseEntity<ResumeDTO> withdrawResume(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.withdrawResume(id));
    }

    @GetMapping("/my-apply")
    public ResponseEntity<PageResponse<ResumeDTO>> findByCurrentUserId(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        PageResponse<ResumeDTO> resumes = resumeService.getByCurrentUserId(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(resumes);
    }
}
