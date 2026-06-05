package com.clubmanagement.controller;

import com.clubmanagement.dto.response.ApiResponse;
import com.clubmanagement.model.Club;
import com.clubmanagement.model.Cluster;
import com.clubmanagement.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Club and Cluster operations.
 */
@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    /**
     * GET /api/clubs — Get all clubs.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Club>>> getAllClubs() {
        List<Club> clubs = clubService.getAllClubs();
        return ResponseEntity.ok(
                ApiResponse.success("All clubs retrieved.", clubs));
    }

    /**
     * GET /api/clubs/{id} — Get club by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Club>> getClubById(@PathVariable Long id) {
        Club club = clubService.getClubById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Club retrieved.", club));
    }

    /**
     * GET /api/clubs/{id}/clusters — Get all clusters for a club.
     */
    @GetMapping("/{id}/clusters")
    public ResponseEntity<ApiResponse<List<Cluster>>> getClubClusters(@PathVariable Long id) {
        List<Cluster> clusters = clubService.getClustersByClub(id);
        return ResponseEntity.ok(
                ApiResponse.success("Clusters retrieved for club.", clusters));
    }
}
