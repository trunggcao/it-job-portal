package com.example.itjobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SkillDTO {

    private Long id;

    @NotBlank(message = "Skill name must not be blank")
    @Size(max = 100, message = "Skill name must not exceed 100 characters")
    private String name;

    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
