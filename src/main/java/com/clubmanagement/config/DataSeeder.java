package com.clubmanagement.config;

import com.clubmanagement.enums.Role;
import com.clubmanagement.model.*;
import com.clubmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Seeds the database with sample data on application startup.
 * Only inserts data if the database is empty (idempotent).
 *
 * Pre-populates:
 * - 4 Venues
 * - 2 Students, 1 Club Head, 1 Faculty Head, 1 Dean/Info Cell
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VenueRepository venueRepository;
    private final ClubRepository clubRepository;
    private final ClusterRepository clusterRepository;
    private final StudentRepository studentRepository;
    private final ClubHeadRepository clubHeadRepository;
    private final FacultyHeadRepository facultyHeadRepository;

    @Override
    public void run(String... args) {
        if (venueRepository.count() > 0 || userRepository.count() > 0) {
            log.info("Database is already seeded with data. Skipping initialization to preserve added events.");
            return;
        }

        log.info("╔══════════════════════════════════════════════╗");
        log.info("║         Seeding Database with Sample Data    ║");
        log.info("╚══════════════════════════════════════════════╝");

        // ─── 1. Create Venues ──────────────────────────────────
        Venue auditorium = venueRepository.findByName("Main Auditorium").orElseGet(() -> venueRepository.save(Venue.builder()
                .name("Main Auditorium")
                .location("Block A, Ground Floor")
                .capacity(500)
                .hasProjector(true)
                .hasAC(true)
                .hasWhiteboard(false)
                .build()));

        Venue seminarHall = venueRepository.findByName("Seminar Hall A").orElseGet(() -> venueRepository.save(Venue.builder()
                .name("Seminar Hall A")
                .location("Block B, 2nd Floor")
                .capacity(100)
                .hasProjector(true)
                .hasAC(true)
                .hasWhiteboard(true)
                .build()));

        Venue lab301 = venueRepository.findByName("Computer Lab 301").orElseGet(() -> venueRepository.save(Venue.builder()
                .name("Computer Lab 301")
                .location("Block C, 3rd Floor")
                .capacity(40)
                .hasProjector(true)
                .hasAC(true)
                .hasWhiteboard(true)
                .build()));

        Venue amphitheatre = venueRepository.findByName("Open Amphitheatre").orElseGet(() -> venueRepository.save(Venue.builder()
                .name("Open Amphitheatre")
                .location("Central Campus")
                .capacity(300)
                .hasProjector(false)
                .hasAC(false)
                .hasWhiteboard(false)
                .build()));

        log.info("✓ Venues verified/created");

        // ─── 2. Create Users ───────────────────────────────────

        // Students
        Student student1 = new Student("Aarav Sharma", "aarav@college.edu", "9876543210",
                "CSE2023001", "Computer Science", 3);
        student1.setRole(Role.STUDENT);
        student1 = studentRepository.save(student1);

        Student student2 = new Student("Priya Patel", "priya@college.edu", "9876543211",
                "CSE2023002", "Computer Science", 3);
        student2.setRole(Role.STUDENT);
        student2 = studentRepository.save(student2);

        log.info("✓ 2 Students created (IDs: {}, {})", student1.getId(), student2.getId());

        // Club Head
        ClubHead clubHead = new ClubHead("Rohan Mehta", "rohan@college.edu", "9876543212");
        clubHead = clubHeadRepository.save(clubHead);
        log.info("✓ Club Head created (ID: {})", clubHead.getId());

        // Faculty Head
        FacultyHead facultyHead = new FacultyHead("Dr. Anita Desai", "anita@college.edu",
                "9876543213", "Computer Science");
        facultyHead = facultyHeadRepository.save(facultyHead);
        log.info("✓ Faculty Head created (ID: {})", facultyHead.getId());

        // Dean / Info Cell (using Faculty entity with DEAN role)
        Faculty dean = new Faculty("Dr. Rajesh Kumar", "dean@college.edu", "9876543214",
                "Administration", "Dean Student Welfare");
        dean.setRole(Role.DEAN);
        userRepository.save(dean);
        log.info("✓ Dean created (ID: {})", dean.getId());



        // ─── 3. Create Clubs ───────────────────────────────────

        Club techClub = Club.builder()
                .name("Tech Innovators Club")
                .description("A student-run club focused on technology, coding, and innovation.")
                .foundedDate(LocalDate.of(2020, 8, 15))
                .clubHead(clubHead)
                .facultyHead(facultyHead)
                .build();
        techClub = clubRepository.save(techClub);

        // Link club head and faculty head back to club
        clubHead.setClub(techClub);
        clubHeadRepository.save(clubHead);
        facultyHead.setClub(techClub);
        facultyHeadRepository.save(facultyHead);

        Club culturalClub = Club.builder()
                .name("Cultural Society")
                .description("Organizes cultural events, performances, and exhibitions.")
                .foundedDate(LocalDate.of(2019, 1, 10))
                .build();
        culturalClub = clubRepository.save(culturalClub);

        log.info("✓ 2 Clubs created");

        // ─── 4. Create Clusters ────────────────────────────────

        // Tech Club clusters
        clusterRepository.save(Cluster.builder()
                .name("Finance").description("Manages club budgets and sponsorships").club(techClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Ideation").description("Brainstorms event ideas and themes").club(techClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Event Management").description("Plans and executes events").club(techClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Public Speaking").description("Handles presentations and hosting").club(techClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Technical").description("Manages technical aspects and workshops").club(techClub).build());

        // Cultural Club clusters
        clusterRepository.save(Cluster.builder()
                .name("Finance").description("Manages budgets for cultural events").club(culturalClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Creative").description("Designs and decorations").club(culturalClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Performance").description("Manages dance, music, and drama").club(culturalClub).build());
        clusterRepository.save(Cluster.builder()
                .name("Logistics").description("Handles venue setup and equipment").club(culturalClub).build());

        log.info("✓ 9 Clusters created");

        log.info("╔══════════════════════════════════════════════╗");
        log.info("║         Database Seeding Complete!           ║");
        log.info("╠══════════════════════════════════════════════╣");
        log.info("║  Venues:       4                             ║");
        log.info("║  Users:        5                             ║");
        log.info("║  Clubs:        2                             ║");
        log.info("║  Clusters:     9                             ║");
        log.info("╠══════════════════════════════════════════════╣");
        log.info("║  Ready for Postman testing!                  ║");
        log.info("╚══════════════════════════════════════════════╝");
    }
}
