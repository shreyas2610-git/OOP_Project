# Club Coordination and Event Management System

A production-quality **Spring Boot 3.x** backend application for managing college club events, multi-level approvals, venue allocation, budgets, student registrations, and notifications.

## 🛠 Tech Stack

| Technology | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.4.1 |
| Spring Data JPA | 3.x |
| PostgreSQL | Latest |
| Maven | 3.x |
| Lombok | Latest |
| Jakarta Validation | 3.x |

## 📋 Prerequisites

1. **Java 21** — [Download](https://adoptium.net/)
2. **Maven 3.x** — [Download](https://maven.apache.org/download.cgi)
3. **PostgreSQL** — [Download](https://www.postgresql.org/download/)
4. **Postman** — [Download](https://www.postman.com/downloads/)
5. **IntelliJ IDEA** (recommended) — [Download](https://www.jetbrains.com/idea/)

## 🚀 Setup Instructions

### 1. Create PostgreSQL Database

```sql
CREATE DATABASE club_management_db;
```

### 2. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/club_management_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

### 3. Build and Run

```bash
# Clone and navigate to project
cd oop_project_ag

# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application starts at **http://localhost:8080**

### 4. Verify

The database will be auto-seeded with sample data on first run. Check the console for the seeding confirmation.

## 📦 Project Structure

```
src/main/java/com/clubmanagement/
├── ClubManagementApplication.java     # Main entry point
├── config/
│   └── DataSeeder.java                # Database seeder (CommandLineRunner)
├── controller/                        # REST Controllers
│   ├── ClubHeadController.java
│   ├── FacultyHeadController.java
│   ├── InfoCellController.java
│   ├── DeanController.java
│   ├── RegistrationController.java
│   ├── NotificationController.java
│   ├── AnalyticsController.java
│   └── ClubController.java
├── dto/                               # Data Transfer Objects
│   ├── request/
│   └── response/
├── enums/                             # Enumerations
│   ├── EventStatus.java
│   ├── EventType.java
│   └── Role.java
├── exception/                         # Custom Exceptions + Global Handler
├── factory/                           # Factory Pattern
│   └── EventFactory.java
├── model/                             # JPA Entities
│   ├── User.java (abstract)
│   ├── Student.java, Faculty.java, Guest.java
│   ├── ClubHead.java, FacultyHead.java
│   ├── Event.java (abstract)
│   ├── Workshop.java, Seminar.java, Competition.java
│   ├── Hackathon.java, GuestLecture.java, CulturalEvent.java
│   ├── Club.java, Cluster.java, Venue.java, Budget.java
│   ├── EventRequest.java, Registration.java
│   ├── GuestRequest.java, Notification.java
├── repository/                        # JPA Repositories
├── service/                           # Business Logic
├── singleton/                         # Singleton Pattern
│   └── NotificationManager.java
├── strategy/                          # Strategy Pattern
│   ├── VenueAllocationStrategy.java
│   ├── AutoSuggestStrategy.java
│   ├── ManualSelectionStrategy.java
│   └── PriorityAllocationStrategy.java
├── template/                          # Template Method Pattern
│   ├── EventApprovalProcess.java
│   └── StandardEventApproval.java
└── util/                              # Utility Interfaces
    ├── Manageable.java
    └── Notifiable.java
```

## 🎯 OOP Concepts Demonstrated

| # | Concept | Implementation |
|---|---|---|
| 1 | Classes & Objects | All entity, service, and controller classes |
| 2 | Abstract Classes | `User`, `Event`, `EventApprovalProcess` |
| 3 | Interfaces | `Approvable`, `Manageable`, `Notifiable`, `VenueAllocationStrategy` |
| 4 | Inheritance | User hierarchy (5 subclasses), Event hierarchy (6 subclasses) |
| 5 | HAS-A (Composition) | Event HAS-A Venue, Budget; Club HAS-MANY Events, Clusters |
| 6 | Runtime Polymorphism | Strategy Pattern, Factory Pattern, `getEventDetails()` |
| 7 | Collections | `List<Registration>`, `List<Notification>`, `Map<EventType, Long>` |
| 8 | Lambda Expressions | Comparators, filters, forEach throughout services |
| 9 | Stream API | AnalyticsService: filter, map, count, sorted, groupingBy |
| 10 | Exception Handling | 7 custom exceptions + GlobalExceptionHandler |
| 11 | Packages | Layered architecture with 12 packages |
| 12 | Design Patterns | Factory, Strategy, Template Method, Singleton |

## 🔄 Event Approval Workflow

```
Club Head creates event
        │
        ▼
┌─────────────────────┐
│ PENDING_FACULTY      │ ← Step 1
│ APPROVAL             │
└─────────┬───────────┘
          │ Faculty Approves
          ▼
┌─────────────────────┐
│ PENDING_INFO_CELL    │ ← Step 2
│                      │
└─────────┬───────────┘
          │ Info Cell checks venue
          ▼
┌─────────────────────┐
│ PENDING_DEAN         │ ← Step 3
│ APPROVAL             │
└─────────┬───────────┘
          │ Dean Approves + Budget Released
          ▼
┌─────────────────────┐
│ APPROVED ✅          │ ← Step 4
│ Open for             │
│ Registrations        │
└─────────────────────┘
```

## 📬 API Endpoints

### Event Management
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events/create` | Create event (Club Head) |
| GET | `/api/events/{id}` | Get event by ID |
| GET | `/api/events` | Get all events |
| GET | `/api/events/my-events?clubHeadId={id}` | Club Head's events |

### Approval Workflow
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events/faculty-approve/{id}?facultyId={fId}` | Faculty approves |
| POST | `/api/events/faculty-reject/{id}?facultyId={fId}` | Faculty rejects |
| GET | `/api/events/pending-faculty` | Pending faculty approval |
| POST | `/api/events/dean-approve/{id}` | Dean approves |
| POST | `/api/events/dean-reject/{id}` | Dean rejects |
| GET | `/api/events/pending-dean` | Pending dean approval |

### Venue Management
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/venues/check/{eventId}?strategy=AUTO` | Check availability |
| POST | `/api/venues/approve/{eventId}` | Approve venue |
| POST | `/api/venues/reject/{eventId}` | Reject venue |
| GET | `/api/venues` | All venues |
| GET | `/api/venues/available?date=&start=&end=` | Available venues |

### Registrations
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/registrations/register` | Register student |
| GET | `/api/registrations/event/{eventId}` | Event registrations |
| GET | `/api/registrations/student/{studentId}` | Student registrations |

### Notifications
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/notifications/user/{userId}` | User notifications |
| PUT | `/api/notifications/{id}/read` | Mark as read |

### Analytics
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/analytics/event/{eventId}/participants` | Participant count |
| GET | `/api/analytics/events/calendar?sortBy=date` | Sorted calendar |
| GET | `/api/analytics/club/{clubId}/summary` | Club summary |
| GET | `/api/analytics/summary` | Global summary |

### Clubs
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/clubs` | All clubs |
| GET | `/api/clubs/{id}` | Club by ID |
| GET | `/api/clubs/{id}/clusters` | Club clusters |

## 🧪 Sample Postman Requests

### 1. Create Event (Workshop)
```json
POST http://localhost:8080/api/events/create
Content-Type: application/json

{
  "eventName": "Spring Boot Workshop",
  "description": "Hands-on workshop on building REST APIs with Spring Boot",
  "date": "2026-07-15",
  "startTime": "10:00:00",
  "endTime": "13:00:00",
  "eventType": "WORKSHOP",
  "requestedVenueId": 3,
  "expectedParticipants": 35,
  "chiefGuestRequired": false,
  "clubId": 1,
  "clubHeadId": 3,
  "foodCost": 5000.0,
  "decorationCost": 2000.0,
  "guestHonorarium": 0.0,
  "printingCost": 1000.0,
  "miscellaneousCost": 500.0,
  "maxTeamSize": 4,
  "toolsRequired": "Laptop, IntelliJ IDEA, PostgreSQL"
}
```

### 2. Faculty Approval
```
POST http://localhost:8080/api/events/faculty-approve/1?facultyId=4&remarks=Looks good
```

### 3. Venue Check (Strategy Pattern)
```
POST http://localhost:8080/api/venues/check/1?strategy=AUTO
```

### 4. Venue Approval
```json
POST http://localhost:8080/api/venues/approve/1
Content-Type: application/json

{
  "venueId": 3,
  "remarks": "Lab 301 is available"
}
```

### 5. Dean Approval
```
POST http://localhost:8080/api/events/dean-approve/1?remarks=Approved. Good initiative.
```

### 6. Student Registration
```json
POST http://localhost:8080/api/registrations/register
Content-Type: application/json

{
  "studentId": 1,
  "eventId": 1
}
```

## 📊 Seeded Data Reference

| Entity | Count | Details |
|---|---|---|
| Students | 2 | Aarav (ID: 1), Priya (ID: 2) |
| Club Head | 1 | Rohan (ID: 3) |
| Faculty Head | 1 | Dr. Anita (ID: 4) |
| Dean | 1 | Dr. Rajesh (ID: 5) |
| Guest | 1 | Vikram (ID: 6) |
| Clubs | 2 | Tech Innovators (ID: 1), Cultural Society (ID: 2) |
| Venues | 4 | Auditorium, Seminar Hall, Lab 301, Amphitheatre |
| Clusters | 9 | Finance, Ideation, Event Mgmt, Public Speaking, Technical, Creative, Performance, Logistics |

> **Note:** IDs are auto-generated and may vary. Check actual IDs after first run.

## 📄 License

This project is developed as an academic course project.
