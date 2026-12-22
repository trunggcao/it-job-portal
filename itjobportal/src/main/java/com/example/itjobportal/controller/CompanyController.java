package com.example.itjobportal.controller;

import com.example.itjobportal.dto.CompanyDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CompanyDTO> createCompany(@Valid @RequestBody CompanyDTO companyDTO){
        CompanyDTO newCompany = companyService.createCompany(companyDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCompany);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CompanyDTO> createCompanyWithImage(
            @Valid @ModelAttribute CompanyDTO companyDTO,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "logo", required = false) MultipartFile logo,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        MultipartFile logoFile = resolveUploadedFile(file, logo, image);
        CompanyDTO newCompany = companyService.createCompany(companyDTO, logoFile);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCompany);
    }

    private MultipartFile resolveUploadedFile(MultipartFile... candidates) {
        MultipartFile namedEmptyCandidate = null;
        for (MultipartFile candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            if (!candidate.isEmpty()) {
                return candidate;
            }
            if (namedEmptyCandidate == null
                    && candidate.getOriginalFilename() != null
                    && !candidate.getOriginalFilename().isBlank()) {
                namedEmptyCandidate = candidate;
            }
        }
        return namedEmptyCandidate;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CompanyDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(companyService.getAllCompanies(page, size));
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyDTO> getCompanyById(@PathVariable Long companyId){
        CompanyDTO company = companyService.getCompanyById(companyId);
        return ResponseEntity.status(HttpStatus.OK).body(company);
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<CompanyDTO> updateCompany(@PathVariable Long companyId, @Valid @RequestBody CompanyDTO companyDTO){
        CompanyDTO updateCompany = companyService.updateCompany(companyId,companyDTO);
        return ResponseEntity.ok(updateCompany);
    }

    @DeleteMapping("/{companyId}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long companyId){
        companyService.deleteCompany(companyId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<CompanyDTO>> findCompanyByNameIgnoreCase(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<CompanyDTO> companies = companyService.findCompanyByNameIgnoreCase(keyword, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(companies);
    }
}
