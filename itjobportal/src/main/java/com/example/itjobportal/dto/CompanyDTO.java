package com.example.itjobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyDTO {
    private Long id;

    @NotBlank(message = "Company name must not be blank")
    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;

    @Size(max = 255, message = "Website must not exceed 255 characters")
    private String website;

    @NotBlank(message = "Company description must not be blank")
    private String description;

    @NotBlank(message = "Company address must not be blank")
    @Size(max = 255, message = "Company address must not exceed 255 characters")
    private String address;

    private String logoUrl;
    private Long employerId;
    private Boolean active;
    private Long activeJobCount;
    private List<CompanyVerificationDTO> companyVerifications;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
