package com.example.itjobportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProjectDTO {
    private Long id;

    @NotBlank(message = "Project name must not be blank")
    @Size(max = 200, message = "Project name must not exceed 200 characters")
    private String projectName;

    @NotNull(message = "Project start date must not be null")
    private LocalDate startDate;

    private LocalDate endDate;

    @NotBlank(message = "Project description must not be blank")
    private String description;

    private List<@Size(max = 500, message = "Project link must not exceed 500 characters") String> linkProjects;

    @JsonIgnore
    @AssertTrue(message = "Project end date must be on or after start date")
    public boolean isEndDateValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
