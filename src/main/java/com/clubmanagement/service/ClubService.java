package com.clubmanagement.service;

import com.clubmanagement.exception.ClubNotFoundException;
import com.clubmanagement.model.Club;
import com.clubmanagement.model.Cluster;
import com.clubmanagement.repository.ClubRepository;
import com.clubmanagement.repository.ClusterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for Club and Cluster operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClubService {

    private final ClubRepository clubRepository;
    private final ClusterRepository clusterRepository;

    public List<Club> getAllClubs() {
        return clubRepository.findAll();
    }

    public Club getClubById(Long id) {
        return clubRepository.findById(id)
                .orElseThrow(() -> new ClubNotFoundException("Club not found with ID: " + id));
    }

    public List<Cluster> getClustersByClub(Long clubId) {
        clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubNotFoundException("Club not found with ID: " + clubId));
        return clusterRepository.findByClubId(clubId);
    }
}
