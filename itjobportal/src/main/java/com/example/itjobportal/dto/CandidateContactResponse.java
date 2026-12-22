package com.example.itjobportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateContactResponse {
    private Long id;
    private Long companyId;
    private String companyName;
    private String companyLogoUrl;
    private Long hrUserId;
    private String hrName;
    private Long candidateId;
    private String candidateName;
    private String subject;
    private String message;
    private String contactEmail;
    private LocalDateTime createdAt;
}
