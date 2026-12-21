package com.example.itjobportal.controller;

import com.example.itjobportal.dto.CompanyVerificationDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.CompanyVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/verifications")
public class CompanyVerificationController {

    private final CompanyVerificationService companyVerificationService;

    @GetMapping("/{id}")
    public ResponseEntity<CompanyVerificationDTO> getById(@PathVariable Long id){
        CompanyVerificationDTO companyVerification = companyVerificationService.getById(id);
        return ResponseEntity.status(HttpStatus.OK).body(companyVerification);
    }

    @PostMapping(value = "/employer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyVerificationDTO> createVerificationWithImages(
            @RequestParam("companyId") Long companyId,
            @RequestParam(value = "employerId", required = false) Long employerId,
            @RequestParam("taxCode") String taxCode,
            @RequestParam("files") List<MultipartFile> files) {
        CompanyVerificationDTO companyVerification = companyVerificationService.createVerificationWithImages(
                companyId, employerId, taxCode, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(companyVerification);
    }

    @PostMapping(value = "/employer", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompanyVerificationDTO> createVerifications(@RequestBody CompanyVerificationDTO companyVerificationDTO){
        CompanyVerificationDTO companyVerification = companyVerificationService.createVerification(companyVerificationDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(companyVerification);

    }
    @GetMapping("/employer/history/{id}")
    public ResponseEntity<List<CompanyVerificationDTO>> getHistory(@PathVariable Long id){
        List<CompanyVerificationDTO> companyVerifications = companyVerificationService.getHistory(id);

        return ResponseEntity.status(HttpStatus.OK).body(companyVerifications);

    }

    @GetMapping("/admin")
    public ResponseEntity<PageResponse<CompanyVerificationDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        PageResponse<CompanyVerificationDTO> companyVerifications = companyVerificationService.getAll(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(companyVerifications);
    }

    @PutMapping("/admin/approve-verification/{id}")
    public ResponseEntity<CompanyVerificationDTO> approveVerification(@PathVariable Long id){
        CompanyVerificationDTO approveVerification = companyVerificationService.approveVerification(id);
        return ResponseEntity.status(HttpStatus.OK).body(approveVerification);
    }

    @PutMapping("/admin/reject-verification/{id}")
    public ResponseEntity<CompanyVerificationDTO> rejectVerification(@PathVariable Long id,
                                                                     @RequestBody java.util.Map<String, String> requestBody){
        String pureReason = requestBody.get("rejectReason");
        CompanyVerificationDTO approveVerification = companyVerificationService.rejectVerification(id, pureReason);
        return ResponseEntity.status(HttpStatus.OK).body(approveVerification);
    }


}
