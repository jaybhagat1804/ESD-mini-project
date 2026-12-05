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

## Project structure (planned)

```
.
├── database/      SQL scripts (create_*.sql, alter_*.sql, insert_*.sql)
├── backend/       Spring Boot application
├── frontend/      React application
└── docs/          Database design document (class diagram, OR mapping)
```

## Development progress

- [x] Section 1 – Repository setup
- [x] Section 2 – Database scripts
- [x] Section 3 – Backend skeleton & JPA entities
- [ ] Section 4 – Repositories, DTOs, services, validation & exception handling
- [ ] Section 5 – REST controllers
- [ ] Section 6 – Google OAuth + RBAC
- [ ] Section 7 – Frontend skeleton & login
- [ ] Section 8 – Offer create / list UI
- [ ] Section 9 – Database design document & demo notes

## Running the backend

```
cd backend
mvn spring-boot:run
```

Runs on `http://localhost:8080`. DB connection defaults to `root` with no password
(XAMPP default); override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` env vars.
Hibernate runs with `ddl-auto=validate`, so the app refuses to start if the entities
and the SQL scripts drift apart.
