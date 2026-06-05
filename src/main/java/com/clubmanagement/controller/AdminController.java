package com.clubmanagement.controller;

import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * POST /api/admin/reset-db — Resets and rich-seeds the database with test data.
     */
    @PostMapping("/reset-db")
    public ResponseEntity<ApiResponse<String>> resetDb() {
        adminService.resetAndReSeed();
        return ResponseEntity.ok(
                ApiResponse.success("Database has been reset and successfully seeded with rich test data.", null));
    }
}
