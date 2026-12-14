package com.example.itjobportal.controller;

import com.example.itjobportal.dto.CompanyDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyDTO> createCompany(@Valid @RequestBody CompanyDTO companyDTO){
        CompanyDTO newCompany = companyService.createCompany(companyDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCompany);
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
