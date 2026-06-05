# API Route Testing Document for Postman & Notion

This document contains all the REST API endpoints of the Club Event Management System. For every single route, the exact **URL** and **Request Body (JSON)** is provided. You can copy-paste these directly into Postman during your evaluation.

---

## 1. Setup & Pre-Verification Endpoints

Use these endpoints to check seeded database records and retrieve structural IDs (`userId`, `clubId`, `venueId`).

### A. Retrieve All Seeded Users
* **Description**: Lists all pre-seeded accounts (Students, Club Heads, Faculty, and Deans).
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/users
```
* **Request Body (JSON)**:
```json
{}
```

---

### B. Retrieve All Venues
* **Description**: Fetches all physical spaces managed in the system.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/venues
```
* **Request Body (JSON)**:
```json
{}
```

---

### C. Retrieve All Clubs
* **Description**: Lists the student organizations in the system.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/clubs
```
* **Request Body (JSON)**:
```json
{}
```

---

### D. Retrieve Clusters by Club
* **Description**: Returns structural sub-teams (e.g. Finance, Technical) inside a specific Club.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/clubs/1/clusters
```
* **Request Body (JSON)**:
```json
{}
```

---

## 2. Event Creation & Approval Pipeline (The Core Workflow)

Follow these steps sequentially to test the multi-stage approval workflow.

### STEP 1: Create an Event Request (Club Head Role)
* **Description**: Club Head Rohan Mehta (`clubHeadId: 3`) submits a proposal for a **Hackathon** event in the Tech Innovators Club (`clubId: 1`) requesting Computer Lab 301 (`requestedVenueId: 3`).
* **Method**: `POST`
* **URL**:
```text
http://localhost:8081/api/events/create
```
* **Request Body (JSON)**:
```json
{
  "eventName": "Tech Innovators AI Hackathon 2026",
  "description": "24-hour coding marathon building AI solutions.",
  "date": "2026-06-15",
  "startTime": "09:00:00",
  "endTime": "17:00:00",
  "eventType": "HACKATHON",
  "requestedVenueId": 3,
  "expectedParticipants": 40,
  "chiefGuestRequired": true,
  "clubId": 1,
  "clubHeadId": 3,
  "foodCost": 15000.0,
  "decorationCost": 5000.0,
  "guestHonorarium": 10000.0,
  "printingCost": 2000.0,
  "miscellaneousCost": 3000.0,
  "durationHours": 24,
  "techStack": "Spring Boot, Java, React"
}
```
* **Note**: Take note of the returned Event ID (usually `1` on fresh seed) in the response JSON.

---

### STEP 2: View Requests Pending Faculty Review (Faculty Head Role)
* **Description**: Lists all event proposals waiting for Faculty Advisor consent.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/events/pending-faculty
```
* **Request Body (JSON)**:
```json
{}
```

---

### STEP 3: Faculty Head Approval (Faculty Head Role)
* **Description**: Faculty Advisor Dr. Anita Desai (`facultyId: 4`) signs off on the event proposal.
* **Method**: `POST`
* **URL**:
```text
http://localhost:8081/api/events/faculty-approve/1?facultyId=4&remarks=Approved conceptually. Proceed with venue checks.
```
* *(Replace `1` in path with the returned Event ID)*
* **Request Body (JSON)**:
```json
{}
```

---

### STEP 4: Query Available Venues using Strategy Pattern (Info Cell / Venue Manager Role)
* **Description**: Query matching venues using dynamic strategies.
* **Method**: `POST`
* **URL Options** (Switch `strategy` query parameter as needed):
  * **Option A (Optimal capacity match)**:
    ```text
    http://localhost:8081/api/venues/check/1?strategy=AUTO
    ```
  * **Option B (Feature checklist & capacity)**:
    ```text
    http://localhost:8081/api/venues/check/1?strategy=PRIORITY
    ```
  * **Option C (All available slots)**:
    ```text
    http://localhost:8081/api/venues/check/1?strategy=MANUAL
    ```
* **Request Body (JSON)**:
```json
{}
```

---

### STEP 5: Assign and Approve Venue (Info Cell / Venue Manager Role)
* **Description**: Formally allocate Computer Lab 301 (`venueId: 3`) to the event.
* **Method**: `POST`
* **URL**:
```text
http://localhost:8081/api/venues/approve/1
```
* **Request Body (JSON)**:
```json
{
  "venueId": 3,
  "remarks": "Computer Lab 301 is slot-free. Approved."
}
```

---

### STEP 6: View Requests Pending Dean Sign-Off (Dean Role)
* **Description**: Lists all events that have cleared faculty and venue checks and require budget release.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/events/pending-dean
```
* **Request Body (JSON)**:
```json
{}
```

---

### STEP 7: Dean Final Approval & Budget Release (Dean Role)
* **Description**: Dean Dr. Rajesh Kumar signs off, releases the funds, and opens registration to students.
* **Method**: `POST`
* **URL**:
```text
http://localhost:8081/api/events/dean-approve/1?remarks=Approved. Budget released.
```
* **Request Body (JSON)**:
```json
{}
```

---

## 3. Student Registration Flow

Once an event is approved, students can register.

### A. Register Student for Approved Event
* **Description**: Registers Aarav Sharma (`studentId: 1`) for the Hackathon (`eventId: 1`).
* **Method**: `POST`
* **URL**:
```text
http://localhost:8081/api/registrations/register
```
* **Request Body (JSON)**:
```json
{
  "studentId": 1,
  "eventId": 1
}
```

---

### B. Fetch Student's Registrations
* **Description**: Retrieves all events that Student Aarav Sharma (`studentId: 1`) has successfully registered for.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/registrations/student/1
```
* **Request Body (JSON)**:
```json
{}
```

---

### C. Get Event Registration Count
* **Description**: Returns the registration tally for a specific event (e.g. ID `1`).
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/registrations/count/1
```
* **Request Body (JSON)**:
```json
{}
```

---

## 4. Notifications & Alerts

Notifications are dispatched during approval transitions and registration.

### A. Fetch Unread Notifications for a User
* **Description**: Gets all unread inbox alerts for Student Aarav Sharma (`userId: 1`).
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/notifications/user/1/unread
```
* **Request Body (JSON)**:
```json
{}
```

### B. Fetch All Notifications for a User
* **Description**: Fetches the full notification history for Student Aarav Sharma (`userId: 1`).
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/notifications/user/1
```
* **Request Body (JSON)**:
```json
{}
```

### C. Mark Notification as Read
* **Description**: Marks notification ID `1` as read.
* **Method**: `PUT`
* **URL**:
```text
http://localhost:8081/api/notifications/1/read
```
* **Request Body (JSON)**:
```json
{}
```

---

## 5. Analytics & Dashboard Reports

### A. Fetch Global Analytics Summary
* **Description**: Computes total clubs, venues, events, approved events, and released budgets.
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/analytics/summary
```
* **Request Body (JSON)**:
```json
{}
```

### B. Fetch Event Calendar (Sorted)
* **Description**: Retrieves a sorted timeline of events.
* **Method**: `GET`
* **URL Options** (Change `sortBy` parameter as needed):
  * **Sort by Date**:
    ```text
    http://localhost:8081/api/analytics/events/calendar?sortBy=date
    ```
  * **Sort by Name**:
    ```text
    http://localhost:8081/api/analytics/events/calendar?sortBy=name
    ```
  * **Sort by Type**:
    ```text
    http://localhost:8081/api/analytics/events/calendar?sortBy=type
    ```
* **Request Body (JSON)**:
```json
{}
```

### C. Fetch Club Summary
* **Description**: Gets total stats, approved events, and spending profiles for Tech Innovators Club (`clubId: 1`).
* **Method**: `GET`
* **URL**:
```text
http://localhost:8081/api/analytics/club/1/summary
```
* **Request Body (JSON)**:
```json
{}
```
