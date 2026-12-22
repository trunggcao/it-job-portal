package com.example.itjobportal.controller;

import com.example.itjobportal.dto.CandidateContactRequest;
import com.example.itjobportal.dto.CandidateContactResponse;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.CandidateContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/contacts")
public class CandidateContactController {

    private final CandidateContactService candidateContactService;

    @PostMapping
    public ResponseEntity<CandidateContactResponse> sendContact(
            @Valid @RequestBody CandidateContactRequest request) {
        CandidateContactResponse response = candidateContactService.sendContact(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/sent")
    public ResponseEntity<PageResponse<CandidateContactResponse>> getSentContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(candidateContactService.getSentContacts(page, size));
    }

    @GetMapping("/received")
    public ResponseEntity<PageResponse<CandidateContactResponse>> getReceivedContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(candidateContactService.getReceivedContacts(page, size));
    }
}
