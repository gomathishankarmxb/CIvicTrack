# CivicTrack diagrams

All diagrams describe the college demonstration application. Seeded accounts, records, and map coordinates are fictional.

## Application architecture

```mermaid
flowchart TB
  subgraph Browser
    UI[Thymeleaf templates]
    JS[Bootstrap, JavaScript, Chart.js, Leaflet]
  end
  subgraph Spring_Boot_MVC
    SEC[Spring Security]
    CTRL[Controllers and validated form DTOs]
    SVC[Services and workflow rules]
    REPO[Spring Data JPA repositories]
  end
  DB[(MySQL 8)]
  IMG[(Local uploads directory)]
  QR[ZXing QR image generation]
  OSM[OpenStreetMap tiles]
  UI --> CTRL
  JS --> CTRL
  CTRL --> SEC
  CTRL --> SVC
  SVC --> REPO
  REPO --> DB
  SVC --> IMG
  CTRL --> QR
  JS --> OSM
```

## Entity relationships

```mermaid
erDiagram
  USERS ||--o{ ASSETS : registers
  USERS ||--o{ COMPLAINTS : reports
  ASSETS o|--o{ COMPLAINTS : concerns
  COMPLAINTS ||--o{ COMPLAINT_STATUS_HISTORY : records
  USERS ||--o{ COMPLAINT_STATUS_HISTORY : changes
  COMPLAINTS ||--o| WORK_ORDERS : generates
  ASSETS ||--o{ WORK_ORDERS : maintained_by
  USERS ||--o{ WORK_ORDERS : assigned_to
  USERS ||--o{ WORK_ORDERS : assigned_by
  WORK_ORDERS ||--o{ WORK_ORDER_UPDATES : tracks
  USERS ||--o{ WORK_ORDER_UPDATES : updates
  WORK_ORDERS ||--o| MAINTENANCE_RECORDS : completes_as
  ASSETS ||--o{ MAINTENANCE_RECORDS : history
  COMPLAINTS ||--o{ MAINTENANCE_RECORDS : resolves
  USERS ||--o{ MAINTENANCE_RECORDS : performs
```

An asset may have many complaints, work orders, and maintenance records. A complaint may be linked to one registered asset and at most one work order. Complaints without a registered asset can be reported by location; an administrator selects an asset before assigning maintenance.

## Complaint and maintenance workflow

```mermaid
stateDiagram-v2
  [*] --> Reported: Citizen submits
  Reported --> Under_Verification: Admin starts review
  Reported --> Verified: Admin verifies
  Under_Verification --> Verified: Admin verifies
  Reported --> Rejected: Admin rejects with reason
  Under_Verification --> Rejected: Admin rejects with reason
  Verified --> Assigned: Admin assigns worker and asset
  Assigned --> In_Progress: Worker accepts and starts
  In_Progress --> Resolved: Worker submits repair, date, and cost
  Resolved --> Closed: Admin verifies repair
```

Work orders have their own update history: `ASSIGNED → ACCEPTED → IN_PROGRESS → COMPLETED`. An administrator can reassign unfinished work; the update is retained. Completed work cannot be reassigned by a worker.

## Request flow

```mermaid
sequenceDiagram
  actor Citizen
  participant Web as Thymeleaf and MVC
  participant Service as Application services
  participant DB as MySQL
  actor Admin
  actor Worker
  Citizen->>Web: Submit issue and optional image
  Web->>Service: Validate and create report
  Service->>DB: Save complaint and first status history
  Admin->>Web: Verify report and assign work
  Web->>Service: Create or reassign work order
  Service->>DB: Save assignment and status history
  Worker->>Web: Accept, start, update, complete
  Web->>Service: Enforce ownership and valid transitions
  Service->>DB: Save updates and maintenance record
  Admin->>Web: Verify completed repair
  Web->>Service: Verify and close complaint
  Service->>DB: Save closure and asset service date
  Citizen->>Web: View private status timeline
```
