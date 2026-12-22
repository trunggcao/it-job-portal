package com.example.itjobportal.controller;

import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.UserDTO;
import com.example.itjobportal.service.JobService;
import com.example.itjobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final JobService jobService;

    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserDTO>> getUserByNameOrEmail(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<UserDTO> users = userService.getUserByNameOrEmail(keyword, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }

    @GetMapping("/jobs")
    public ResponseEntity<PageResponse<JobDTO>> getJobsForAdmin(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.getJobsForAdmin(status, isActive, page, size));
    }

    @GetMapping("/jobs/pending")
    public ResponseEntity<PageResponse<JobDTO>> getPendingJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.getJobsForAdmin("PENDING", null, page, size));
    }

    @PutMapping("/jobs/{id}/approve")
    public ResponseEntity<JobDTO> approveJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.approveJob(id));
    }

    @PutMapping("/jobs/{id}/reject")
    public ResponseEntity<JobDTO> rejectJob(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> requestBody) {
        String rejectReason = requestBody != null ? requestBody.get("rejectReason") : null;
        return ResponseEntity.ok(jobService.rejectJob(id, rejectReason));
    }
}
