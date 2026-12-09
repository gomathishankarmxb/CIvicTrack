# CivicTrack — Public Infrastructure Asset Monitoring System

CivicTrack is a college Community/Societal Project demonstrating how residents and maintenance teams can coordinate public infrastructure care. It provides an asset inventory, citizen issue reporting, administrator verification and assignment, worker updates, complaint tracking, maintenance history, dashboards, reports, GIS mapping, and QR codes.

**All seeded accounts, records, and map coordinates are fictional demonstration data. This is not a real municipal deployment and is not based on a stakeholder survey or field implementation.**

## Technology stack

Java 21, Spring Boot 3.5, Spring MVC, Spring Data JPA, Spring Security, Spring Validation, Thymeleaf, Maven, MySQL 8, Bootstrap 5, CSS, JavaScript, Chart.js, Leaflet.js, OpenStreetMap, ZXing, JUnit 5, and Mockito.

The app is a single Spring Boot MVC project. It does not need a separate frontend service, an external geocoding key, or an external QR service.

## Architecture

Controllers handle web requests and validated form binding. Services enforce workflow and ownership rules. Repositories handle database access. JPA entities model relationships. `ExpenseDashboardService` is the central source for the fictional corporate expense plan and calculates its totals, budget metrics, category shares, and monthly distribution. Those example figures remain separate from recorded maintenance costs. Thymeleaf renders pages; JavaScript handles chart drawing, map filters, confirmations, and small interface behaviors.

```mermaid
flowchart LR
  Browser[Thymeleaf, Bootstrap, JavaScript] --> MVC[Spring MVC controllers]
  MVC --> Security[Spring Security]
  MVC --> Services[Application services]
  Services --> Repositories[Spring Data JPA]
  Repositories --> DB[(MySQL 8)]
  Services --> Files[Local uploads directory]
  MVC --> QR[ZXing QR generator]
  Browser --> Tiles[OpenStreetMap tiles]
```

See [docs/diagrams.md](docs/diagrams.md) for the ER diagram, application layers, and workflow diagrams.

## Features

- Secure login, citizen registration, BCrypt password hashes, and `ADMIN`, `CITIZEN`, `WORKER` roles.
- Asset registration, search, filtering, sorting, pagination, image upload, condition tracking, and archive-with-history behavior.
- Unique asset, complaint, and work-order references.
- Citizen complaint submission with category, severity, location, description, optional photo, and private status tracking.
- Complaint review/verification/rejection; worker assignment and reassignment; worker accept/start/progress/complete flow; administrator repair verification and closure.
- Chronological complaint and work-order histories and an asset maintenance record with repair, worker, date, cost, and verification.
- Role-specific dashboards with database-backed Chart.js visualizations.
- An explicitly fictional corporate expense plan on the administrator dashboard and reports; annual figures total ₹27.00 Cr against a ₹30.00 Cr budget, and monthly/chart values are derived from one central category list. These figures are demonstration examples, not audited company data or maintenance records.
- Leaflet/OpenStreetMap asset map, ZXing QR PNG downloads, and CSV exports for assets, complaints, and maintenance records.
- Fictional seed data: 20 assets, 15 complaints, 5 workers, 5 citizens, one administrator, and assignments in different states.

## Database schema

Core tables: `users`, `assets`, `complaints`, `complaint_status_history`, `work_orders`, `work_order_updates`, and `maintenance_records`. Foreign keys connect reports, assignments, status changes, and repairs to accounts and assets. User email and asset/complaint/work-order codes are unique; the complaint link in a work order is one-to-one. Role, condition, status, severity, date, and assignment fields are indexed.

`spring.jpa.hibernate.ddl-auto=update` creates or updates the local schema at startup. Demo records are inserted only when `users` is empty. Set `DEMO_DATA_ENABLED=false` to skip seeding. Use a fresh database for the complete sample dataset.

## Prerequisites

- Java 21 JDK
- Maven 3.6.3 or later
- Docker Compose v2 for the included MySQL 8.4 service, or an existing MySQL 8 server

Database passwords are read from environment variables and are not embedded in application configuration.

## Setup and run

1. Copy `.env.example` to `.env` and change the local MySQL passwords.

   ```bash
   cp .env.example .env
   ```

2. Start MySQL.

   ```bash
   docker compose up -d mysql
   ```

3. Export the `.env` values and start CivicTrack.

   ```bash
   set -a
   source .env
   set +a
   mvn spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080). Hibernate creates the schema and fictional sample records are inserted on first startup.

For an existing MySQL server, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the environment, create the database, and grant the local account permission to create/alter tables.

### Demo accounts

`DEMO_PASSWORD` controls the seed password; its default is `CivicTrackDemo!2026`. All seeded accounts use that password.

| Role | Email |
|---|---|
| Administrator | `admin@civictrack.local` |
| Citizens | `citizen1@civictrack.local` through `citizen5@civictrack.local` |
| Workers | `worker1@civictrack.local` through `worker5@civictrack.local` |

These credentials are for classroom demonstration only. Change the password before sharing a running instance and disable demo seeding outside a demo environment. Seeding runs only when there are no users.

## Role workflows

**Citizen:** create an account, browse assets, report an issue with an optional image, and follow its reference and status history. Citizens can access only their own complaint and upload.

**Administrator:** register/archive assets, filter reports, start review, verify or reject with a reason, assign/reassign work, review progress and cost, verify repairs and close complaints, manage citizen/worker accounts, view analytics, and download CSVs.

**Worker:** view only assigned jobs, accept, start, add progress notes, then submit repair details, date, and cost. Completed work waits for administrator verification.

## Security and validation

- BCrypt hashing, session authentication, role-restricted routes, CSRF protection, and service-level ownership checks.
- Public registration creates only citizens; only admins can create workers.
- Server-side validation checks descriptions, categories, severity, coordinates, dates, and costs. Latitude/longitude must be entered together.
- Image uploads accept PNG/JPEG, enforce a 5 MB and dimension limit, verify image contents, use generated UUID filenames, and are stored outside the static web root.
- Complaint photos are served only to their reporter, administrators, and the assigned worker.
- Asset archive preserves related history. CSV fields are quoted and formula-leading values are guarded.

## GIS, QR, and uploads

The map uses stored coordinates with OpenStreetMap tiles and attribution. CivicTrack does not geocode addresses or invent coordinates for real infrastructure. Seeded points are fictional sample locations. Map tiles and CDN libraries need an internet connection; no API key is required. ZXing generates QR PNGs locally and each code opens the public asset page.

Photos are stored in `./uploads` by default. Set `UPLOAD_DIR` to change the location. Back up this directory with the database if uploaded images must be retained.

## Tests

Run the service-level workflow tests and package build:

```bash
mvn test
mvn package
```

Tests cover login with BCrypt credentials, citizen role creation and password encoding, asset creation and editing, complaint submission, verification and privacy, role-restricted access, worker assignment and ownership, status transitions, repair verification, maintenance record creation, and expense totals/percentages/monthly allocations. For a live demo, use a fresh seeded database and exercise all three role workflows.

## Screenshots

Capture the administrator overview, public asset directory, citizen complaint tracker, worker assignment details, and infrastructure map after starting the application. Add images under `docs/screenshots/` and link them here. Screenshots are not committed yet; capture them from the running fictional demo.

## Project structure

`src/main/java/com/civictrack/` separates `config`, `domain`, `exception`, `repository`, `service`, and `web` packages. Templates and static files live under `src/main/resources/`; tests mirror service packages under `src/test/`; diagrams live under `docs/`.

## Limitations

This is a local college demo using a local photo directory, one MySQL database, and public OpenStreetMap tiles. It has no external messaging, geocoding, deployment secrets, or production monitoring configured. A real deployment would need environment-specific operations, security, and backup review.
