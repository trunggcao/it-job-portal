package com.example.itjobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BlogCreateRequest {
    @NotBlank(message = "Blog title must not be blank")
    @Size(max = 255, message = "Blog title must not exceed 255 characters")
    private String title;

    @NotBlank(message = "Blog content must not be blank")
    private String content;

    @NotNull(message = "Blog category ID must not be null")
    private Long categoryId;

    private boolean published;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String image;
}
