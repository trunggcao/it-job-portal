package com.example.itjobportal.controller;

import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.UserDTO;
import com.example.itjobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserDTO>> getUserByNameOrEmail(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<UserDTO> users = userService.getUserByNameOrEmail(keyword, page, size);
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }
}
