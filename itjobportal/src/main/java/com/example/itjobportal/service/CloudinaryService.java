package com.example.itjobportal.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private final Cloudinary cloudinary;

    public void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded image file must not be empty");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        boolean hasFilename = filename != null && !filename.isBlank();
        boolean isImageContentType = contentType != null && contentType.toLowerCase().startsWith("image/");
        boolean isOctetStream = "application/octet-stream".equalsIgnoreCase(contentType);
        boolean hasAllowedExtension = hasFilename && ALLOWED_IMAGE_EXTENSIONS.stream()
                .anyMatch(ext -> filename.toLowerCase().endsWith(ext));

        if (hasFilename && !hasAllowedExtension) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only image files (JPG, JPEG, PNG, WEBP, GIF) are allowed"
            );
        }
        if (!isImageContentType && !(hasAllowedExtension && (contentType == null || isOctetStream))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only image files (JPG, JPEG, PNG, WEBP, GIF) are allowed"
            );
        }
    }

    public String uploadImage(MultipartFile file, String folderName) {
        validateImageFile(file);
        return uploadFile(file, folderName);
    }

    public String uploadFile(MultipartFile file, String folderName){
        if (file.isEmpty()){
            throw new RuntimeException("Empty file");
        }
        try {
            Map<String, Object> options = new HashMap<>();
            // it_job_portal/cvs or it_job_portal/avatars
            options.put("folder", "it_job_portal/" + folderName);

            //
            String contentType = file.getContentType();
            if (contentType != null && contentType.startsWith("image/")) {
                options.put("resource_type", "image");
            } else {
                options.put("resource_type", "raw");
            }

            // Đẩy dữ liệu byte của file lên Cloudinary
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), options);

            // Trả về đường link URL (bắt đầu bằng https) của file trên Cloudinary
            return (String) uploadResult.get("secure_url");

        } catch (IOException e) {
            throw new RuntimeException("Lỗi upload file lên Cloudinary: " + e.getMessage());
        }
    }
}
