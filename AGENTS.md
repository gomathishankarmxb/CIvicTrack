# CivicTrack – Project Instructions

## Project Identity
CivicTrack is a full-stack Java web application for Public Infrastructure Asset Monitoring and Maintenance Management.

## Technology Restrictions
- Java 21
- Spring Boot
- Maven
- Spring MVC
- Spring Data JPA
- Spring Security
- MySQL 8
- Thymeleaf
- HTML, CSS, JavaScript
- Bootstrap 5
- Chart.js
- Leaflet.js

Do not introduce alternative backend frameworks or unnecessary technologies without justification.

## Coding Standards
1. Follow clean layered MVC architecture.
2. Keep controllers, services, repositories and entities separate.
3. Use meaningful class and variable names.
4. Avoid duplicate code.
5. Keep methods focused and readable.
6. Use DTOs for request and response handling where appropriate.
7. Implement proper exception handling.
8. Validate user inputs on both frontend and backend.
9. Use secure password hashing.
10. Follow Java OOP principles.

## Database Rules
- Use MySQL with JPA/Hibernate.
- Maintain proper foreign-key relationships.
- Avoid duplicate records.
- Use appropriate constraints and indexes.
- Never hardcode database credentials.
- Provide sample demonstration data.

## UI/UX Rules
- Maintain a consistent professional SaaS dashboard design.
- Use responsive layouts.
- Keep navigation consistent.
- Avoid unfinished pages and nonfunctional buttons.
- Use reusable UI components.
- Ensure all dashboard statistics come from actual database queries.

## Security
- Implement role-based access control.
- Roles: ADMIN, CITIZEN, WORKER.
- Never expose passwords or sensitive user information.
- Validate file uploads.
- Prevent unauthorized access to records.

## Development Workflow
1. Inspect existing code before making changes.
2. Explain the implementation approach for major changes.
3. Implement features completely rather than creating placeholders.
4. Run Maven tests after significant changes.
5. Fix compilation errors and runtime errors.
6. Do not remove working features when adding new ones.
7. Update README documentation when necessary.
8. Keep the project runnable throughout development.

## Important Project Requirements
The following workflows must always remain functional:

1. Asset registration and management.
2. Citizen infrastructure issue reporting.
3. Administrator maintenance assignment.
4. Worker maintenance progress updates.
5. Citizen complaint tracking.
6. Asset maintenance history.

GIS maps and QR codes are additional features and must not compromise the core workflows.

## Academic Requirements
This is a college Community/Societal Project.

Keep the implementation understandable enough for a student to explain during a technical viva.

Use realistic fictional demonstration data. Never claim that fictional data represents an actual municipal deployment or stakeholder survey.

Prioritize correctness, reliability, security, maintainability and demonstrable functionality over unnecessary complexity.