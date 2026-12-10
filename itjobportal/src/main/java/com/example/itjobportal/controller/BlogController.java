package com.example.itjobportal.controller;

import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.entity.Blog;
import com.example.itjobportal.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/blogs")
public class BlogController {
    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<PageResponse<Blog>> getPublishedBlogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(blogService.getPublishedBlogs(page, size));
    }

    // GET BLOG DETAIL
    @GetMapping("/{id}")
    public ResponseEntity<Blog> getBlogDetail(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(blogService.getPublishedBlogDetail(id));
    }

    // GET BLOG BY CATEGORY
    @GetMapping("/category/{id}")
    public ResponseEntity<PageResponse<Blog>> getBlogsByCategory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(blogService.getPublishedBlogsByCategory(id, page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<Blog>> searchBlogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(blogService.searchPublishedBlogs(null, keyword, page, size));
    }

    //SEARCH BY CATEGORY
    @GetMapping("/category/{id}/search")
    public ResponseEntity<PageResponse<Blog>> searchBlogsByCategory(
            @PathVariable Long id,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(blogService.searchPublishedBlogs(id, keyword, page, size));
    }
}
