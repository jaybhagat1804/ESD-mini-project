# Demo & Viva Guide – Slice 8.4 Placement Add Offer

## 1. Before the demo

| # | Check |
|---|-------|
| 1 | XAMPP Control Panel → MySQL **Start** |
| 2 | Fresh data: run `drop_tables`, `create_tables`, `alter_tables`, `insert_data` (see README) |
| 3 | `echo $env:GOOGLE_CLIENT_ID` prints the client id (new terminal after `setx`) |
| 4 | Terminal 1: `cd backend` → `mvn spring-boot:run` |
| 5 | Terminal 2: `cd frontend` → `npm run dev` |
| 6 | Browser window for **Admin**, incognito window for **Normal User** |
| 7 | Optional: `cd backend` → `mvn test` (22 tests, all green) |

Accounts:

| Role | Google account | Department |
|------|----------------|------------|
| Admin | `jaybhagat02701@gmail.com` | Outreach |
| Normal User | `jaybhagat412@gmail.com` | Accounts |
| Not registered (rejection demo) | any other Google account | – |

## 2. Demo script

### 2.1 Google OAuth with roles (deliverable 3c)
1. Open `http://localhost:5173` → redirected to **/login** → *Sign in with Google* → Admin account.
2. Navbar shows name, photo and **ADMIN** badge; *+ New offer*, *Edit*, *Delete* are visible.
3. Incognito → Normal User account → **USER** badge, list only, no buttons.
4. As Normal User type `http://localhost:5173/offers/new` → "You do not have permission".
5. Sign in with an unregistered Google account → "Login failed: Account … is not registered as an employee".
6. *Logout* → back to the login page.

### 2.2 Normal flow (deliverable 3a)
As Admin:
1. *+ New offer* → Microsoft, profile "SDE Intern", intake 10, tick minimum grade **7.5**,
   domains **M.Tech CSE + iMTech CSE**, no specialisation → *Create offer*.
2. Green banner; the row shows both domains and **All specialisations**.
3. *Edit* → untick minimum grade, add **Data Science** → *Save changes* → row shows **No minimum**.
4. Create an offer with **nothing selected** (e.g. Qualcomm "Intern") → **All domains / All specialisations / No minimum**.
5. *Delete* → *Yes* → row disappears.
6. Show the data in MySQL:
   ```sql
   SELECT p.id, o.name, p.profile, p.minimum_grade, f.domain_id, f.specialisation_id
   FROM placement p JOIN organisations o ON o.id = p.organisation_id
   LEFT JOIN placement_filter f ON f.placement_id = p.id;
   ```

### 2.3 Exception flows (deliverable 3b)

| Action | Where it is caught | What is shown |
|--------|--------------------|---------------|
| Submit empty form | React `validate()` | Errors under organisation, profile, intake |
| Intake 0 / 1001, grade 11, grade 7.555 | React + `@Min/@Max/@DecimalMax/@Digits` | Field error |
| Google + "software engineer" (already exists) | `PlacementService` → 409 | Red banner "An offer for profile … already exists for Google" |
| `http://localhost:5173/offers/999/edit` | `ResourceNotFoundException` → 404 | "Offer with id 999 not found" |
| Delete the same offer in two tabs | 404 | "Offer with id … not found" |
| Stop the backend, click anything | `client.js` | "Cannot reach the server" |
| Normal User calls a write API (devtools / Postman) | `SecurityConfig` + `@PreAuthorize` → 403 | JSON "Access denied" |
| Not logged in, open `http://localhost:8080/api/offers` | `JsonSecurityErrorWriter` → 401 | JSON "Login required" |
| `http://localhost:8080/api/offers/abc` (logged in) | `GlobalExceptionHandler` → 400 | "Invalid value 'abc' for parameter 'id'" |
| `DELETE FROM organisations WHERE name='Google';` in MySQL | FK `ON DELETE RESTRICT` | DB refuses (offer references it) |

No expected error produces a 500: everything goes through `GlobalExceptionHandler`
or `JsonSecurityErrorWriter` and returns the same JSON error format.

## 3. Request flow (where the code lives)

```
React page (OfferFormPage.jsx)
  → api/offerApi.js → api/client.js        (session cookie, X-XSRF-TOKEN, ApiError)
  → Vite proxy /api → Spring Boot :8080
  → SecurityConfig                          (login? ADMIN for writes? CSRF?)
  → PlacementController                     (@Valid PlacementRequest, @PreAuthorize)
  → PlacementService                        (business rules, @Transactional)
  → PlacementRepository / JPA entities      (Placement, PlacementFilter, …)
  → MariaDB academic_erp                    (constraints as last line of defence)
  ← PlacementMapper → PlacementResponse (JSON)
  ← errors: GlobalExceptionHandler → ErrorResponse (JSON)
```

## 4. Where to change the software (deliverable 3d)

### Add a new field to an offer (e.g. `package_lpa`, salary in LPA)
| Layer | File | Change |
|-------|------|--------|
| DB | `database/alter_tables.sql` (or a new `alter_add_package.sql`) | `ALTER TABLE placement ADD package_lpa DECIMAL(6,2);` (+ CHECK) |
| DB | `database/insert_data.sql` | sample values |
| Entity | `entity/Placement.java` | `@Column(name = "package_lpa") private BigDecimal packageLpa;` |
| Input | `dto/PlacementRequest.java` | field + validation annotations |
| Output | `dto/PlacementResponse.java` | field |
| Mapping | `mapper/PlacementMapper.java` | pass the field into the response |
| Logic | `service/PlacementService.applyFields()` | `placement.setPackageLpa(...)` |
| UI form | `pages/OfferFormPage.jsx` | `EMPTY_FORM`, `validate`, `toRequest`, `fromOffer`, JSX input |
| UI list | `pages/OffersPage.jsx` | new table column |
| Docs | `docs/db-design.template.html`, `docs/build_pdf.py` | class diagram & mapping; re-run `python docs/build_pdf.py` |

Hibernate runs with `ddl-auto=validate`, so if the entity and the SQL disagree the app refuses to start.

### Add a new eligibility constraint type (e.g. graduation year)
Add a nullable `batch_year` column to `placement_filter` and extend the CHECK to "exactly one of three";
add the field to `PlacementFilter` with a `forBatchYear()` factory; `batchYears` list in
`PlacementRequest` / `PlacementResponse`; resolve it in `PlacementService.addFilters()`;
split it out in `PlacementMapper`; add a `CheckboxGroup` in `OfferFormPage.jsx` and a column in `OffersPage.jsx`.

### Add a new master-data option (e.g. a new domain or organisation)
Data only: `INSERT` into `domains` / `specialisation` / `organisations`. The drop-downs read them
from `/api/domains`, `/api/specialisations`, `/api/organisations` – no code change.

### Change who is Admin / add a user
- New Admin: `INSERT` an employee with the Outreach department (and add them as a test user in Google Cloud).
- Different admin department: `app.admin-department` in `application.properties`.
- Logic: `security/RoleService.resolveRole()`.

### Add a new role (e.g. read-only STUDENT)
`security/Role.java` (enum value) → `RoleService` (when to assign it) → `SecurityConfig` /
`@PreAuthorize` (what it may access) → frontend `ProtectedRoute role=…` and `isAdmin` checks.

### Change a validation rule (e.g. max intake 500)
`dto/PlacementRequest.java` (`@Max`) + `OfferFormPage.jsx` `validate()` + DB CHECK in `create_tables.sql`
if it should be enforced in the database too.

### Add a new business rule (e.g. intake ≤ total students of selected domains)
`service/PlacementService` → throw `InvalidRequestException` (400) or a new exception mapped in
`exception/GlobalExceptionHandler`; the UI shows it automatically in the error banner.

### Add a new endpoint (e.g. search offers by organisation)
`repository/PlacementRepository` (query method) → `service/PlacementService` → `controller/PlacementController`
(`@GetMapping`) → `SecurityConfig` rule if not covered → `api/offerApi.js` → page.

## 5. Likely viva questions

| Question | Short answer |
|----------|--------------|
| How is "multiple or none" stored? | `placement_filter` rows; each row is one domain **or** one specialisation (CHECK). No rows of a kind = open to all. `minimum_grade` NULL = no criteria. |
| Why one filter table instead of two join tables? | Follows the Academic ERP reference UML (`Placement_Filter`); the XOR CHECK keeps rows unambiguous. Two join tables would also be valid. |
| Why are FKs in `alter_tables.sql`? | Tables can be created in any order; relationships are added once all tables exist. |
| Why `ON DELETE CASCADE` only for filters? | Composition – filters have no meaning without their offer. Master data uses RESTRICT so offers are never silently changed. |
| How is the role decided? | `ErpOidcUserService` looks up the Google email in `employees`; Outreach → ADMIN, other departments → USER, unknown → rejected. |
| Where is the client secret? | Environment variables `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET`; only `${...}` placeholders are committed. |
| How do you avoid 500 errors? | Bean Validation + service checks + `@RestControllerAdvice` mapping each exception to 4xx; security errors written as JSON 401/403. |
| What is the CSRF token for? | The session is a cookie, so another site could forge requests; writes must echo the `XSRF-TOKEN` cookie in the `X-XSRF-TOKEN` header. |
| Why DTOs instead of returning entities? | Decouples API from schema, avoids lazy-loading issues and exposing internal fields. |
| Why flush before re-adding filters on update? | Hibernate inserts before deletes; re-adding the same domain would violate `UNIQUE(placement_id, domain_id)`. |
