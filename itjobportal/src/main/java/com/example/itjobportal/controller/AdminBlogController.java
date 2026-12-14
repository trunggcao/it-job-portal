package com.example.itjobportal.controller;

import com.example.itjobportal.dto.BlogCreateRequest;
import com.example.itjobportal.dto.BlogUpdateRequest;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.entity.Blog;
import com.example.itjobportal.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/blogs/admin")
public class AdminBlogController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<Blog> createBlog(@Valid @RequestBody BlogCreateRequest request) {
        // request.getImage() bây giờ đã là URL (String) từ Cloudinary gửi về
        Blog created = blogService.createBlog(request, request.getImage());

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Blog> updateBlog(
            @PathVariable Long id,
            @Valid @RequestBody BlogUpdateRequest request) {

        // request.getImage() là URL ảnh mới (hoặc ảnh cũ) dạng String
        Blog updated = blogService.updateBlog(id, request, request.getImage());

        return ResponseEntity.status(HttpStatus.OK).body(updated);
    }

    // DELETE BLOG
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBlog(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.ok("Delete blog successfully");
    }

    // GET BLOG DETAIL
    @GetMapping("/{id}")
    public ResponseEntity<Blog> getBlogDetail(@PathVariable Long id) {
        Blog blog = blogService.getBlogById(id);
        return ResponseEntity.status(HttpStatus.OK).body(blog);
    }

    // GET ALL BLOGS
    @GetMapping
    public ResponseEntity<PageResponse<Blog>> getAllBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Blog> blogs = blogService.getAllBlogs(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(blogs);
    }

    // PUBLISH / UNPUBLISH
    @PostMapping("/{id}/publish")
    public ResponseEntity<Blog> publishBlog(
            @PathVariable Long id,
            @RequestParam boolean published
    ) {
        Blog blog = blogService.publishBlog(id, published);
        return ResponseEntity.status(HttpStatus.OK).body(blog);
    }

    @GetMapping("/category/{id}")
    public ResponseEntity<PageResponse<Blog>> getBlogsByCategory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Blog> blogs = blogService.getBlogsByCategory(id, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(blogs);
    }

}
