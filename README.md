# Academic ERP – Placement Add Offer (Slice 8.4)

Individual mini project for **CSE513B – Enterprise Software Development**.

## Allocated use case – 8.4 Placement Add Offer

> Allow the employee of outreach department to login and create a new offer by providing
> information such as organisation, domains (MTech CSE, iMTech ECE), specialisations
> (Theory & Systems, Data Science), minimum grade and maximum intake. For all constraints
> give an option to select multiple or no options (e.g. organisation has no minimum grade
> criteria or accepts multiple domains).

### Functional requirements

| # | Requirement |
|---|-------------|
| FR1 | Only an employee of the **Outreach** department can create / edit / delete offers. |
| FR2 | An offer has an organisation, profile, description, maximum intake and optional minimum grade. |
| FR3 | An offer may target **zero or more domains** (zero = open to all domains). |
| FR4 | An offer may target **zero or more specialisations** (zero = open to all specialisations). |
| FR5 | Minimum grade is optional (empty = no grade criteria). |
| FR6 | Login via **Google OAuth** with role-based access: **Admin** and **Normal User**. |
| FR7 | Invalid input and expected errors return meaningful 4xx responses, never a 500. |

### Roles (RBAC)

| Role | Who | Permissions |
|------|-----|-------------|
| `ADMIN` | Employee of the Outreach department | Create, update, delete and view offers |
| `USER` | Any other registered user (e.g. student / other employee) | View offers only |

Separate Google accounts are used for the Admin and Normal User logins.

### Relevant tables (from the Academic ERP UML)

`placement`, `placement_filter`, `organisations`, `domains`, `specialisation`,
`employees`, `departments`

## Tech stack

| Layer | Technology |
|-------|------------|
| Frontend | React (Vite) |
| Backend | Spring Boot 3 (Java 17), Spring Data JPA, Spring Security OAuth2 |
| Database | MariaDB 10.4 (XAMPP, MySQL compatible) |

## Database setup

Start MySQL from the XAMPP Control Panel, then run from the project root
(`insert_data.sql` contains the Admin / Normal User Google emails):

```
C:\xampp\mysql\bin\mysql.exe -u root -e "source database/create_tables.sql"
C:\xampp\mysql\bin\mysql.exe -u root -e "source database/alter_tables.sql"
C:\xampp\mysql\bin\mysql.exe -u root -e "source database/insert_data.sql"
```

To reset, run `database/drop_tables.sql` first, then the three scripts above.

## Project structure

```
.
├── database/      SQL scripts (create_*.sql, alter_*.sql, insert_*.sql)
├── backend/       Spring Boot application
├── frontend/      React application
└── docs/          Database_Design.pdf, DEMO_GUIDE.md, PDF generator
```

## Development progress

- [x] Section 1 – Repository setup
- [x] Section 2 – Database scripts
- [x] Section 3 – Backend skeleton & JPA entities
- [x] Section 4 – Repositories, DTOs, services, validation & exception handling
- [x] Section 5 – REST controllers
- [x] Section 6 – Google OAuth + RBAC
- [x] Section 7 – Frontend skeleton & login
- [x] Section 8 – Offer create / list UI
- [x] Section 9 – Database design document & demo notes

## Running the backend

Set the Google OAuth credentials once (new terminal needed afterwards):

```
setx GOOGLE_CLIENT_ID "<client-id>"
setx GOOGLE_CLIENT_SECRET "<client-secret>"
```

```
cd backend
mvn spring-boot:run
```

Runs on `http://localhost:8080`. DB connection defaults to `root` with no password
(XAMPP default); override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` env vars.
Hibernate runs with `ddl-auto=validate`, so the app refuses to start if the entities
and the SQL scripts drift apart.

## Running the frontend

```
cd frontend
npm install        # first time only
npm run dev
```

Open `http://localhost:5173`. The Vite dev server proxies `/api` to the backend on
port 8080, so the browser talks to a single origin and the session / `XSRF-TOKEN`
cookies work without CORS. Both the backend and the frontend must be running.

| Path | Page | Access |
|------|------|--------|
| `/login` | "Sign in with Google"; shows the reason if the backend rejected the login | Anyone |
| `/offers` | Offer list: organisation, profile, domains, specialisations, min. grade, intake | ADMIN, USER |
| `/offers/new` | Create offer form | ADMIN |
| `/offers/:id/edit` | Edit offer form (pre-filled) | ADMIN |

Delete is done from the list with an inline confirmation. Empty domain / specialisation
selections are shown as "All domains" / "All specialisations", an empty grade as "No minimum".

Form errors are shown in two layers: client-side checks (same rules as the backend) under
each field, and backend errors (`fieldErrors` → under the field; 404 / 409 / 400 messages →
banner at the top), so the server-side validation is still visible when demonstrated.

## Tests

```
cd backend
mvn test
```

`PlacementServiceTest` runs against the local `academic_erp` database (MySQL must be
running and seeded). Each test is rolled back, so the data is left unchanged.

## Business rules & error handling

| Rule | Where | Response |
|------|-------|----------|
| Not logged in | `JsonSecurityErrorWriter` | 401 |
| USER tries to create / update / delete | `SecurityConfig` + `@PreAuthorize` | 403 |
| Missing / invalid CSRF token on a write | Spring Security CSRF filter | 403 |
| Google account not in `employees` | `ErpOidcUserService` | login rejected, redirect with `?error=` |
| Required fields, intake 1–1000, grade 0–10 (2 decimals) | `PlacementRequest` (Bean Validation) | 400 + `fieldErrors` |
| Organisation must exist | `PlacementService` | 404 |
| Every selected domain / specialisation must exist | `PlacementService` | 400 listing missing ids |
| Duplicate ids in a selection are ignored | `PlacementService` | – |
| One offer per (organisation, profile), case-insensitive | `PlacementService` | 409 |
| Offer not found on read / update / delete | `PlacementService` | 404 |
| Malformed JSON / wrong types | `GlobalExceptionHandler` | 400 |
| DB constraint violation | `GlobalExceptionHandler` | 409 |

## REST API

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description | Success |
|--------|----------|-------------|---------|
| GET | `/offers` | List all offers (newest first) | 200 |
| GET | `/offers/{id}` | Get one offer | 200 |
| POST | `/offers` | Create an offer | 201 + `Location` header |
| PUT | `/offers/{id}` | Update an offer (replaces its domains / specialisations) | 200 |
| DELETE | `/offers/{id}` | Delete an offer and its filters | 204 |
| GET | `/organisations` | Organisation drop-down | 200 |
| GET | `/domains` | Domain drop-down | 200 |
| GET | `/specialisations` | Specialisation drop-down | 200 |

Example request body (`domainIds` / `specialisationIds` / `minimumGrade` may be omitted or empty):

```json
{
  "organisationId": 1,
  "profile": "Software Engineer",
  "description": "Backend and distributed systems",
  "intake": 5,
  "minimumGrade": 8.0,
  "domainIds": [1, 3],
  "specialisationIds": [1, 2]
}
```

Error responses share one format:

```json
{
  "timestamp": "2026-12-05T11:51:36.98",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/offers",
  "fieldErrors": { "intake": "Maximum intake must be at least 1" }
}
```

## Authentication & authorisation

1. Browser goes to `http://localhost:8080/oauth2/authorization/google` → Google login.
2. Google redirects back to `/login/oauth2/code/google`; `ErpOidcUserService` looks up the
   email in `employees`:
   - department **Outreach** → `ROLE_ADMIN`
   - any other department → `ROLE_USER`
   - not an employee / unverified email → login rejected
3. On success the browser is redirected to the frontend with a session cookie;
   on failure to `/login?error=<reason>`.
4. `GET /api/auth/me` returns the current user and role and sets the `XSRF-TOKEN` cookie;
   write requests must echo it in the `X-XSRF-TOKEN` header.
5. `POST /api/auth/logout` ends the session (204).

| Endpoint | Anonymous | USER | ADMIN |
|----------|-----------|------|-------|
| `GET /api/offers`, `GET /api/offers/{id}`, lookups, `/api/auth/me` | 401 | ✔ | ✔ |
| `POST / PUT / DELETE /api/offers/**` | 401/403 | 403 | ✔ |

To make another account an admin, insert it into `employees` with the Outreach department
(the admin department name is configurable via `app.admin-department`).

## Documentation

| File | Contents |
|------|----------|
| `docs/Project_Report.pdf` | Project report (architecture, design, security, testing, commit history) |
| `docs/Database_Design.pdf` | Deliverable #2: class diagram, OR mapping, SQL scripts |
| `docs/DEMO_GUIDE.md` | Demo script (normal / exception / OAuth flows), where-to-change map, viva Q&A |

Regenerate the PDFs (needs Chrome or Edge):

```
python docs/build_pdf.py
python docs/build_report.py
```
