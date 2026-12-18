package com.example.itjobportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateContactRequest {

    private Long profileId;

    private Long candidateId;

    @NotBlank(message = "Subject must not be blank")
    @Size(max = 255, message = "Subject must not exceed 255 characters")
    private String subject;

    @NotBlank(message = "Message must not be blank")
    private String message;

    @JsonIgnore
    @AssertTrue(message = "Either profileId or candidateId must be provided")
    public boolean isTargetCandidateProvided() {
        return profileId != null || candidateId != null;
    }
}
