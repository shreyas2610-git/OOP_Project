package com.clubmanagement.service;

import com.clubmanagement.enums.EventStatus;
import com.clubmanagement.enums.EventType;
import com.clubmanagement.enums.Role;
import com.clubmanagement.model.*;
import com.clubmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ClubHeadRepository clubHeadRepository;
    private final FacultyHeadRepository facultyHeadRepository;
    private final VenueRepository venueRepository;
    private final ClubRepository clubRepository;
    private final ClusterRepository clusterRepository;
    private final EventRepository eventRepository;
    private final EventRequestRepository eventRequestRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationRepository notificationRepository;
    private final BudgetRepository budgetRepository;

    @Transactional
    public void resetAndReSeed() {
        log.info("Starting database reset and rich re-seeding...");

        // 1. Delete all existing records
        registrationRepository.deleteAll();
        notificationRepository.deleteAll();
        eventRequestRepository.deleteAll();
        eventRepository.deleteAll();
        budgetRepository.deleteAll();
        clusterRepository.deleteAll();
        clubRepository.deleteAll();
        userRepository.deleteAll();
        venueRepository.deleteAll();

        log.info("Database cleared successfully. Starting seeding...");

        // 2. Seed 6 Venues
        List<Venue> venues = new ArrayList<>();
        venues.add(venueRepository.save(Venue.builder().name("Main Auditorium").location("Block A, Ground Floor").capacity(500).hasProjector(true).hasAC(true).hasWhiteboard(false).build()));
        venues.add(venueRepository.save(Venue.builder().name("Seminar Hall A").location("Block B, 2nd Floor").capacity(100).hasProjector(true).hasAC(true).hasWhiteboard(true).build()));
        venues.add(venueRepository.save(Venue.builder().name("Seminar Hall B").location("Block B, 3rd Floor").capacity(80).hasProjector(true).hasAC(true).hasWhiteboard(true).build()));
        venues.add(venueRepository.save(Venue.builder().name("Computer Lab 301").location("Block C, 3rd Floor").capacity(40).hasProjector(true).hasAC(true).hasWhiteboard(true).build()));
        venues.add(venueRepository.save(Venue.builder().name("Computer Lab 302").location("Block C, 4th Floor").capacity(30).hasProjector(true).hasAC(false).hasWhiteboard(true).build()));
        venues.add(venueRepository.save(Venue.builder().name("Open Amphitheatre").location("Central Campus").capacity(300).hasProjector(false).hasAC(false).hasWhiteboard(false).build()));
        log.info("✓ Seeded 6 Venues");

        // 3. Seed Users (Dean first)
        Faculty dean = new Faculty("Dr. Rajesh Kumar", "dean@college.edu", "9876543214", "Administration", "Dean Student Welfare");
        dean.setRole(Role.DEAN);
        dean = (Faculty) userRepository.save(dean);

        // Faculty Heads
        FacultyHead fh1 = facultyHeadRepository.save(new FacultyHead("Dr. Anita Desai", "anita@college.edu", "9876543213", "Computer Science"));
        FacultyHead fh2 = facultyHeadRepository.save(new FacultyHead("Dr. Meera Sen", "meera@college.edu", "9876543220", "Electrical Eng"));
        FacultyHead fh3 = facultyHeadRepository.save(new FacultyHead("Dr. Vikas Rao", "vikas@college.edu", "9876543221", "Mechanical Eng"));

        // Club Heads
        ClubHead ch1 = clubHeadRepository.save(new ClubHead("Rohan Mehta", "rohan@college.edu", "9876543212"));
        ClubHead ch2 = clubHeadRepository.save(new ClubHead("Aisha Sen", "aisha@college.edu", "9876543222"));
        ClubHead ch3 = clubHeadRepository.save(new ClubHead("Kabir Dev", "kabir@college.edu", "9876543223"));
        log.info("✓ Seeded 6 Staff/Leads");

        // 4. Seed Clubs
        Club techClub = clubRepository.save(Club.builder().name("Tech Innovators Club").description("A student-run club focused on technology and coding.").foundedDate(LocalDate.of(2020, 8, 15)).clubHead(ch1).facultyHead(fh1).build());
        ch1.setClub(techClub); clubHeadRepository.save(ch1);
        fh1.setClub(techClub); facultyHeadRepository.save(fh1);

        Club culturalClub = clubRepository.save(Club.builder().name("Cultural Society").description("Organizes music, dance, and theater performances.").foundedDate(LocalDate.of(2019, 1, 10)).clubHead(ch2).facultyHead(fh2).build());
        ch2.setClub(culturalClub); clubHeadRepository.save(ch2);
        fh2.setClub(culturalClub); facultyHeadRepository.save(fh2);

        Club sportsClub = clubRepository.save(Club.builder().name("Sports Club").description("Arranges inter-college athletic tournaments.").foundedDate(LocalDate.of(2021, 3, 5)).clubHead(ch3).facultyHead(fh3).build());
        ch3.setClub(sportsClub); clubHeadRepository.save(ch3);
        fh3.setClub(sportsClub); facultyHeadRepository.save(fh3);
        log.info("✓ Seeded 3 Clubs");

        // Seed Clusters
        String[] techClusters = {"Finance", "Ideation", "Event Management", "Public Relations", "Technical"};
        for (String cName : techClusters) {
            clusterRepository.save(Cluster.builder().name(cName).description("Tech sub-team").club(techClub).build());
        }
        String[] cultClusters = {"Creatives", "Logistics", "Performers"};
        for (String cName : cultClusters) {
            clusterRepository.save(Cluster.builder().name(cName).description("Cultural sub-team").club(culturalClub).build());
        }
        String[] sportsClusters = {"Athletics", "Outdoor Games", "Equipment Management"};
        for (String cName : sportsClusters) {
            clusterRepository.save(Cluster.builder().name(cName).description("Sports sub-team").club(sportsClub).build());
        }
        log.info("✓ Seeded Clusters");

        // 5. Seed 30+ Students
        String[] studentNames = {
                "Aarav Sharma", "Priya Patel", "Karan Malhotra", "Sneha Iyer", "Aditya Goel",
                "Ananya Birla", "Riya Sen", "Siddharth Roy", "Neha Dhupia", "Varun Dhawan",
                "Alia Bhatt", "Ranbir Kapoor", "Deepika Padukone", "Ranveer Singh", "Priyanka Chopra",
                "Katrina Kaif", "Vicky Kaushal", "Sid Malhotra", "Kiara Advani", "Rajkummar Rao",
                "Ayushmann Khurrana", "Kartik Aaryan", "Sara Ali Khan", "Janhvi Kapoor", "Ishaan Khatter",
                "Ananya Panday", "Kriti Sanon", "Shraddha Kapoor", "Tiger Shroff", "Varun Tej",
                "Vijay Deverakonda", "Rashmika Mandanna", "Samantha Ruth"
        };
        String[] depts = {"Computer Science", "Information Tech", "Electronics", "Mechanical", "Civil"};
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < studentNames.length; i++) {
            String name = studentNames[i];
            String email = name.toLowerCase().replace(" ", "") + "@college.edu";
            String phone = "987654" + String.format("%04d", 3000 + i);
            String roll = "CSE2023" + String.format("%03d", i + 1);
            String dept = depts[i % depts.length];
            Integer year = (i % 4) + 1;

            Student student = new Student(name, email, phone, roll, dept, year);
            student.setRole(Role.STUDENT);
            
            // Assign some students to clubs
            if (i % 3 == 0) {
                student.setClub(techClub);
            } else if (i % 3 == 1) {
                student.setClub(culturalClub);
            } else {
                student.setClub(sportsClub);
            }

            students.add(studentRepository.save(student));
        }
        log.info("✓ Seeded {} Students", students.size());

        // 6. Seed 12+ Events
        List<Event> events = new ArrayList<>();
        Random rand = new Random();

        // Let's create specific events to guarantee different statuses
        // Event 1: APPROVED Hackathon
        events.add(createAndSaveEvent(
                "Sapphire AI Hackathon", "24-Hour AI Coding Sprint", LocalDate.of(2026, 6, 15),
                LocalTime.of(9, 0), LocalTime.of(17, 0), EventType.HACKATHON, EventStatus.APPROVED,
                venues.get(3), 40, techClub, ch1, 12000.0, 5000.0, 10000.0, 2000.0, 1000.0
        ));
        // Event 2: APPROVED Cultural Dance Concert
        events.add(createAndSaveEvent(
                "Rhythm Fest 2026", "Annual inter-college dance faceoff", LocalDate.of(2026, 6, 18),
                LocalTime.of(16, 0), LocalTime.of(20, 0), EventType.CULTURAL, EventStatus.APPROVED,
                venues.get(0), 450, culturalClub, ch2, 20000.0, 30000.0, 15000.0, 5000.0, 5000.0
        ));
        // Event 3: APPROVED Guest Lecture on Cloud
        events.add(createAndSaveEvent(
                "Cloud Computing Trends", "Expert lecture on AWS/GCP architecture", LocalDate.of(2026, 6, 20),
                LocalTime.of(10, 0), LocalTime.of(12, 0), EventType.GUEST_LECTURE, EventStatus.APPROVED,
                venues.get(1), 90, techClub, ch1, 2000.0, 1000.0, 12000.0, 500.0, 500.0
        ));
        // Event 4: APPROVED Sports Tournament
        events.add(createAndSaveEvent(
                "Championship Arena", "Inter-college basketball matches", LocalDate.of(2026, 6, 22),
                LocalTime.of(9, 0), LocalTime.of(18, 0), EventType.COMPETITION, EventStatus.APPROVED,
                venues.get(5), 250, sportsClub, ch3, 5000.0, 10000.0, 5000.0, 2000.0, 3000.0
        ));

        // Event 5: PENDING_FACULTY_APPROVAL
        events.add(createAndSaveEvent(
                "RoboWars Challenge", "Lego and Arduino robot matches", LocalDate.of(2026, 6, 25),
                LocalTime.of(11, 0), LocalTime.of(15, 0), EventType.COMPETITION, EventStatus.PENDING_FACULTY_APPROVAL,
                venues.get(4), 25, techClub, ch1, 1000.0, 2000.0, 0.0, 1000.0, 1000.0
        ));
        // Event 6: PENDING_INFO_CELL
        events.add(createAndSaveEvent(
                "Symphony Night", "Acoustic music concert", LocalDate.of(2026, 6, 28),
                LocalTime.of(18, 0), LocalTime.of(21, 0), EventType.CULTURAL, EventStatus.PENDING_INFO_CELL,
                venues.get(0), 400, culturalClub, ch2, 5000.0, 20000.0, 5000.0, 2000.0, 2000.0
        ));
        // Event 7: PENDING_DEAN_APPROVAL
        events.add(createAndSaveEvent(
                "Web Dev Bootcamp", "3-Day React and Node tutorial series", LocalDate.of(2026, 7, 2),
                LocalTime.of(9, 0), LocalTime.of(13, 0), EventType.WORKSHOP, EventStatus.PENDING_DEAN_APPROVAL,
                venues.get(2), 70, techClub, ch1, 3000.0, 1000.0, 15000.0, 1000.0, 2000.0
        ));

        // Event 8: REJECTED Seminar
        events.add(createAndSaveEvent(
                "Quantum Computing Intro", "Introductory webinar on qubits", LocalDate.of(2026, 7, 5),
                LocalTime.of(14, 0), LocalTime.of(16, 0), EventType.SEMINAR, EventStatus.REJECTED,
                venues.get(2), 50, techClub, ch1, 1000.0, 0.0, 8000.0, 0.0, 1000.0
        ));
        // Event 9: VENUE_REJECTED Competition
        events.add(createAndSaveEvent(
                "FIFA Esports League", "Console gaming challenge", LocalDate.of(2026, 7, 10),
                LocalTime.of(10, 0), LocalTime.of(17, 0), EventType.COMPETITION, EventStatus.VENUE_REJECTED,
                venues.get(3), 35, culturalClub, ch2, 2000.0, 5000.0, 10000.0, 1000.0, 1000.0
        ));

        // Event 10: APPROVED Workshop
        events.add(createAndSaveEvent(
                "Design Systems 101", "Figma design and UI/UX patterns", LocalDate.of(2026, 7, 12),
                LocalTime.of(10, 0), LocalTime.of(13, 0), EventType.WORKSHOP, EventStatus.APPROVED,
                venues.get(4), 28, techClub, ch1, 1500.0, 1000.0, 5000.0, 500.0, 500.0
        ));
        // Event 11: APPROVED Seminar
        events.add(createAndSaveEvent(
                "Fintech Revolution", "Seminar on blockchain payments", LocalDate.of(2026, 7, 15),
                LocalTime.of(11, 0), LocalTime.of(13, 0), EventType.SEMINAR, EventStatus.APPROVED,
                venues.get(1), 85, sportsClub, ch3, 2000.0, 2000.0, 10000.0, 1000.0, 1000.0
        ));
        // Event 12: APPROVED Cultural Play
        events.add(createAndSaveEvent(
                "Hamlet Retold", "Theatre play adaptation", LocalDate.of(2026, 7, 18),
                LocalTime.of(15, 0), LocalTime.of(18, 0), EventType.CULTURAL, EventStatus.APPROVED,
                venues.get(0), 400, culturalClub, ch2, 5000.0, 15000.0, 10000.0, 3000.0, 2000.0
        ));
        log.info("✓ Seeded 12 Events in various states");

        // 7. Seed 60+ Registrations
        // Only APPROVED events accept registrations. Let's find all approved events:
        List<Event> approvedEvents = new ArrayList<>();
        for (Event e : events) {
            if (e.getStatus() == EventStatus.APPROVED) {
                approvedEvents.add(e);
            }
        }

        int regCount = 0;
        // Distribute registrations from our 33 seeded students
        for (Student student : students) {
            // Each student registers for 2-3 approved events randomly
            int numRegs = 2 + rand.nextInt(2); // 2 or 3
            for (int k = 0; k < numRegs; k++) {
                Event target = approvedEvents.get((student.getId().intValue() + k) % approvedEvents.size());
                
                // Avoid duplicates
                if (registrationRepository.findByStudentIdAndEventId(student.getId(), target.getId()).isEmpty()) {
                    registrationRepository.save(Registration.builder()
                            .student(student)
                            .event(target)
                            .registeredAt(LocalDateTime.now().minusDays(rand.nextInt(10)).minusHours(rand.nextInt(24)))
                            .build());
                    regCount++;
                }
            }
        }
        log.info("✓ Seeded {} registrations across APPROVED events", regCount);
        log.info("Reset and seeding completed successfully!");
    }

    private Event createAndSaveEvent(
            String name, String description, LocalDate date, LocalTime start, LocalTime end,
            EventType type, EventStatus status, Venue venue, Integer expected, Club club,
            ClubHead requester, Double food, Double deco, Double guest, Double print, Double misc) {

        // 1. FACTORY PATTERN: Create Event subclass
        Event event;
        switch (type) {
            case WORKSHOP -> {
                Workshop w = new Workshop();
                w.setMaxTeamSize(4);
                w.setToolsRequired("Figma, Laptop");
                event = w;
            }
            case SEMINAR -> {
                Seminar s = new Seminar();
                s.setTopicArea("Technology");
                s.setSpeakerCount(2);
                event = s;
            }
            case COMPETITION -> {
                Competition c = new Competition();
                c.setPrizePool(25000.0);
                c.setMaxTeams(16);
                event = c;
            }
            case HACKATHON -> {
                Hackathon h = new Hackathon();
                h.setDurationHours(24);
                h.setTechStack("Java, Spring, React");
                event = h;
            }
            case GUEST_LECTURE -> {
                GuestLecture gl = new GuestLecture();
                gl.setLecturerName("Dr. Sarah Jenkins");
                gl.setLecturerBio("Distinguished Architect");
                event = gl;
            }
            case CULTURAL -> {
                CulturalEvent ce = new CulturalEvent();
                ce.setPerformanceType("Live Show");
                ce.setEquipmentNeeded("Mics, Sound System");
                event = ce;
            }
            default -> event = new Seminar();
        }

        event.setName(name);
        event.setDescription(description);
        event.setDate(date);
        event.setStartTime(start);
        event.setEndTime(end);
        event.setEventType(type);
        event.setExpectedParticipants(expected);
        event.setChiefGuestRequired(false);
        event.setStatus(status);
        event.setClub(club);
        event.setVenue(venue);

        // Create Budget
        Budget budget = Budget.builder()
                .foodCost(food)
                .decorationCost(deco)
                .guestHonorarium(guest)
                .printingCost(print)
                .miscellaneousCost(misc)
                .approved(status == EventStatus.APPROVED)
                .build();
        budget.calculateTotalBudget();
        Budget savedBudget = budgetRepository.save(budget);
        event.setBudget(savedBudget);

        Event savedEvent = eventRepository.save(event);

        // Create tracking request
        EventRequest request = EventRequest.builder()
                .event(savedEvent)
                .requestedBy(requester)
                .status(status)
                .remarks("Seeded proposal")
                .createdAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();
        eventRequestRepository.save(request);

        return savedEvent;
    }
}
