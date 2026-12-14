package com.example.itjobportal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class CandidateProfileDTO {
    private Long id;

    @NotBlank(message = "Profile title must not be blank")
    @Size(max = 150, message = "Profile title must not exceed 150 characters")
    private String title;

    @NotNull(message = "Years of experience must not be null")
    @Min(value = 0, message = "Years of experience must not be negative")
    @Max(value = 60, message = "Years of experience must not exceed 60")
    private Integer yearsOfExperience;

    private Boolean isOpenToWork;

    @NotEmpty(message = "Skills list must not be empty")
    private List<SkillDTO> skills;

    private List<ProjectDTO> projects;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;
}
