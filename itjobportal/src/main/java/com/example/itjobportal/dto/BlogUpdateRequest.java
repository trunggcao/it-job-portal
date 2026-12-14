package com.example.itjobportal.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BlogUpdateRequest {

    @Pattern(regexp = ".*\\S.*", message = "Blog title must not be blank")
    @Size(max = 255, message = "Blog title must not exceed 255 characters")
    private String title;

    @Pattern(regexp = "(?s).*\\S.*", message = "Blog content must not be blank")
    private String content;

    private Long categoryId;

    private String image;

    private Boolean published;
}
