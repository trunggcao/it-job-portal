package com.example.itjobportal.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobDTO {

    private Long id;

    @NotBlank(message = "Job name must not be blank")
    @Size(max = 200, message = "Job name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Location must not be blank")
    @Size(max = 255, message = "Location must not exceed 255 characters")
    private String location;

    @DecimalMin(value = "0.0", inclusive = true, message = "Salary must not be negative")
    private Double salary;

    @NotBlank(message = "Job level must not be blank")
    private String level;

    @NotBlank(message = "Job description must not be blank")
    private String description;

    @NotNull(message = "Start date must not be null")
    private LocalDate startDate;

    @NotNull(message = "End date must not be null")
    private LocalDate endDate;

    private boolean isActive;
    private String status;
    private Long companyId;
    private String companyName;
    private String companyLogoUrl;

    @NotEmpty(message = "Skills list must not be empty")
    private List<SkillDTO> skills;

    @JsonAlias({"other_skill", "other_skills"})
    private List<@Size(max = 100, message = "Other skill name must not exceed 100 characters") String> otherSkills;

    private LocalDateTime createdAt;
    private LocalDateTime updateAt;

    @NotBlank(message = "Job requirement must not be blank")
    private String requirement;

    @NotBlank(message = "Job type must not be blank")
    private String typeJob;

    private Integer pointsCharged;
    private Integer remainingPoints;
    private Long applicationCount;

    @JsonIgnore
    @AssertTrue(message = "End date must be on or after start date")
    public boolean isEndDateValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
