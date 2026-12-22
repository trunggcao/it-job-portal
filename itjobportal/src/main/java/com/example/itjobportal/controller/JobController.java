package com.example.itjobportal.controller;

import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobDTO> createJob(@Valid @RequestBody JobDTO jobDTO){
        JobDTO newJob = jobService.createJob(jobDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newJob);
    }

    @GetMapping
    public ResponseEntity<PageResponse<JobDTO>> getAllJob(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<JobDTO> jobs = jobService.getAllJob(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(jobs);
    }

    @GetMapping("/active")
    public ResponseEntity<PageResponse<JobDTO>> getActiveJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<JobDTO> jobs = jobService.getActiveJobs(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(jobs);
    }

    @PutMapping("/{id}")
    public  ResponseEntity<JobDTO> updateJob(@PathVariable Long id, @Valid @RequestBody JobDTO jobDTO){
        JobDTO jobUpdated = jobService.updateJob(id, jobDTO);
        return ResponseEntity.status(HttpStatus.OK).body(jobUpdated);
    }

    @RequestMapping(value = "/{id}/close", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<JobDTO> closeJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.closeJob(id));
    }
    @GetMapping("/{id}")
    public  ResponseEntity<JobDTO> getJobById(@PathVariable Long id){
        JobDTO job = jobService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(job);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteJob(@PathVariable Long id){
        jobService.deleteJob(id);
        return ResponseEntity.status(HttpStatus.OK).body("Delete success");
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<JobDTO>> searchJobs(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String typeJob,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String searchName = (name != null && !name.isBlank()) ? name : keyword;
        PageResponse<JobDTO> jobs = jobService.searchJobs(searchName, location, level, typeJob, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(jobs);
    }

    @GetMapping("/calculate-points")
    public ResponseEntity<Map<String, Object>> calculatePostingPoints(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        int months = jobService.calculateBillingMonths(startDate, endDate);
        int totalPoints = months * JobService.POINTS_PER_MONTH;
        return ResponseEntity.ok(Map.of(
                "startDate", startDate,
                "endDate", endDate,
                "months", months,
                "pointsPerMonth", JobService.POINTS_PER_MONTH,
                "totalPoints", totalPoints
        ));
    }

    @GetMapping("/employer/my-jobs")
    public ResponseEntity<List<JobDTO>> getMyCompanyJobs() {
        List<JobDTO> myJobs = jobService.getJobByCurrentEmployer();
        return ResponseEntity.ok(myJobs);
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<List<JobDTO>> getJobsByCompanyId(@PathVariable Long id){
        List<JobDTO> jobs = jobService.getJobByCompanyId(id);
        return ResponseEntity.status(HttpStatus.OK).body(jobs);
    }
}
