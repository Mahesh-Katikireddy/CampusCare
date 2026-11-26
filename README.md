# CampusCare

### Smart Campus Service Management System

**Report an issue. Assign the right technician. Verify the repair.**

CampusCare is a campus maintenance application that connects students, staff, technicians, and administrators in one service-request workflow. Users report infrastructure issues with an exact typed location, technicians document repairs, and the original reporter confirms whether the issue has been fixed before the request closes.

The full local application uses **React, Java, Spring Boot microservices, Hibernate/JPA, MySQL, and REST APIs**. A separate sample-tour mode can showcase the interface on GitHub Pages without a running backend.

![CampusCare administrator dashboard with request totals and repair status](docs/screenshots/09-admin-dashboard.jpg)

> Screenshot data is fictional. Dashboard and workflow captures below were taken from the actual sample-tour interface. They illustrate the UI; they are not evidence of production usage or live MySQL records. The login and registration captures show the local frontend forms without submitting credentials.

[Overview](#what-the-project-solves) · [Features](#features) · [Screenshots](#screenshots) · [Architecture](#architecture) · [Run locally](#run-the-full-application-locally) · [Sample tour](#sample-tour-and-github-pages) · [API](#rest-api-overview)

## What the project solves

A campus issue needs more than a complaint: it needs a precise location, a responsible technician, a visible status, and confirmation that the repair worked. CampusCare keeps those steps together so reporters can track their own requests and administrators can understand campus-wide maintenance activity.

Typical examples include power failures, leaking pipes, classroom damage, Wi-Fi problems, and cleaning requests.

## Features

| Feature | What it does |
|---|---|
| Role-based workspaces | Separate views for students, staff, technicians, and administrators |
| Registration and login | Students, staff, and technicians create local accounts; admin accounts are provisioned separately |
| Typed issue location | Users enter a building, floor, room, or landmark rather than selecting a fixed location dropdown |
| Priority calculation | Severity, affected-user count, and facility importance determine a P0–P3 priority |
| Technician assignment | Matching specialty, availability, and current workload determine assignment at request creation |
| Repair tracking | Assigned technicians start work and submit repair notes |
| Reporter verification | The person who submitted the issue approves the repair or returns it for further work |
| Request history | Repair and verification actions appear in an activity timeline |
| Admin oversight | Campus-wide requests, repair states, location hotspots, and technician workload |
| Reports and CSV export | Service demand, priority distribution, repair pipeline, closure rate, and exportable records |
| Search and filters | Find requests by text, status, priority, service category, or reporting period |
| Sample tour | Explore all four roles using isolated, temporary sample records |

### Roles and responsibilities

| Role | Main actions | Visibility |
|---|---|---|
| Student | Report an issue, track progress, verify a repair | Own requests |
| Staff | Report facility issues, track progress, verify a repair | Own requests |
| Technician | View assignments, start work, add repair notes, mark resolved, change availability | Assigned requests |
| Administrator | Monitor issues, inspect histories, view reports, export summaries | All campus requests |

The admin dashboard provides oversight. The assigned technician documents the repair, and the original reporter verifies it. A technician cannot close a request by approving their own repair.

## Request lifecycle

```mermaid
stateDiagram-v2
    [*] --> OPEN: Issue reported
    OPEN --> ASSIGNED: Matching technician available
    ASSIGNED --> IN_PROGRESS: Technician starts work
    IN_PROGRESS --> RESOLVED: Repair note submitted
    RESOLVED --> CLOSED: Reporter confirms the fix
    RESOLVED --> IN_PROGRESS: Reporter rejects with a note
    CLOSED --> [*]
```

**Resolved means repair submitted; closed means reporter verified.** If no suitable technician is available when a local Java request is created, it remains `OPEN`. Register an available technician with the matching specialty before creating a local demonstration request.

### Priority and assignment

```text
Priority score = (severity × 12) + affected-user points + (facility importance × 4)
```

Severity and facility importance range from 1 to 5.

| People affected | Points |
|---|---:|
| 1–9 | 5 |
| 10–29 | 10 |
| 30–99 | 15 |
| 100 or more | 20 |

| Score | Priority |
|---|---|
| 80–100 | P0 — Critical |
| 60–79 | P1 — High |
| 40–59 | P2 — Medium |
| Below 40 | P3 — Low |

**Example:** severity 5, 120 affected users, and importance 5 gives `60 + 20 + 20 = 100`, so the request receives **P0**.

Assignment first matches the service specialty and availability, then chooses the technician with the lowest active workload. Name order breaks ties. Requests awaiting reporter verification do not count as active repair workload. The current Java version does not automatically rebalance queued requests after a technician registers.

## Screenshots

Open any image to inspect it at its original resolution. All images are stored in this repository, so the README does not depend on externally hosted screenshot links.

<details open>
<summary><strong>1. Login, registration, and the sample-tour entry</strong></summary>

The local frontend provides sign-in and registration forms. The sample tour offers direct entry into a fictional Student, Staff, Technician, or Admin account.

![CampusCare local sign-in page](docs/screenshots/14-login.jpg)

![Registration form with student, staff, and technician role options](docs/screenshots/15-registration.jpg)

![Sample tour role chooser](docs/screenshots/01-tour-roles.jpg)

</details>

<details>
<summary><strong>2. Student and staff reporting</strong></summary>

Personal dashboards show active requests, completed repairs awaiting verification, and closed requests. The report form captures a description, freely typed location, service category, severity, facility importance, and affected-user count.

![Student dashboard](docs/screenshots/02-student-dashboard.jpg)

![Report form showing a typed campus location](docs/screenshots/03-report-issue.jpg)

![Staff dashboard](docs/screenshots/04-staff-dashboard.jpg)

</details>

<details>
<summary><strong>3. Technician repair, reporter verification, and closure</strong></summary>

The technician sees assigned work and documents the repair. The reporter then reviews the repair and confirms closure. These screenshots include a sample P0 request moving through repair and verification.

![Technician dashboard](docs/screenshots/05-technician-dashboard.jpg)

![Technician repair note and resolve action](docs/screenshots/06-technician-repair.jpg)

![Reporter review and verification controls](docs/screenshots/07-reporter-verification.jpg)

![Reporter-verified closure and request history](docs/screenshots/08-verified-closure.jpg)

</details>

<details>
<summary><strong>4. Administrator requests, campus issues, reports, and workload</strong></summary>

Administrators can inspect all requests, filter service demand, identify campus issue locations, and distinguish active repairs from repairs awaiting verification.

![Campus-wide request list and filters](docs/screenshots/10-admin-requests.jpg)

![Campus issue location summaries](docs/screenshots/11-campus-issues.jpg)

![Admin service demand, repair pipeline, and priority reports](docs/screenshots/12-admin-reports.jpg)

![Technician workload and availability](docs/screenshots/13-technician-workload.jpg)

</details>

## Technology stack

| Layer | Technologies |
|---|---|
| Frontend | React 19, Vite, JavaScript, CSS, Lucide icons |
| Backend | Java 17 source target, Spring Boot 3.5.7, REST APIs |
| Persistence | Spring Data JPA, Hibernate, MySQL 8.4 |
| Authentication | BCrypt password hashing, opaque expiring bearer sessions |
| Build and runtime | Maven, npm, Docker Compose, Nginx |
| Public sample showcase | GitHub Pages with a static frontend build |

## Architecture

The local application has three independently running Spring Boot services behind one Nginx gateway. Each database belongs to its service; the services communicate through HTTP APIs.

```mermaid
flowchart TD
    UI[React frontend] --> G[Nginx gateway]
    G --> D[Directory service]
    G --> T[Ticket service]
    G --> R[Report service]
    D --> DD[(Directory MySQL)]
    T --> TD[(Ticket MySQL)]
    T -->|Identity and directory lookup| D
    R -->|Session validation| D
    R -->|Request aggregates| T
```

| Service | Internal port | Responsibility |
|---|---:|---|
| Directory | 8081 | Accounts, authentication, technicians, and campus assets |
| Ticket | 8082 | Requests, priority, assignment, repairs, and verification |
| Report | 8083 | Administrator report aggregates |
| Web gateway | 80 | Frontend assets and same-origin API routing |

Docker exposes the web gateway at **http://localhost:8080**. Database and Java service ports are internal to the Compose network by default.

### Main project files

| Path | Purpose |
|---|---|
| `src/main.jsx` | Authentication, reporting, and technician workspaces |
| `src/AdminDashboard.jsx` | Campus-wide admin dashboard |
| `src/domain.mjs` | Frontend priority, assignment, and sample data |
| `src/workflow.mjs` | Frontend ownership and verification helpers |
| `src/tour.mjs`, `src/Tour.jsx` | Sample identities and tour controls |
| `backend/directory-service/` | Directory and authentication service |
| `backend/ticket-service/` | Request lifecycle service |
| `backend/report-service/` | Report service |
| `compose.yaml` | Local MySQL, Java, and web containers |
| `nginx.conf` | Frontend and API gateway configuration |
| `docs/screenshots/` | README screenshots |

The Pages-ready edition also includes `.github/workflows/deploy-pages.yml`, `GITHUB_PAGES_GUIDE.md`, and `LOCAL_JAVA_GUIDE.md`. Some earlier source packages contain additional hosted-database files under `db/` or `drizzle/`; these are not the databases used by the local Java/MySQL stack.

## Run the full application locally

### Prerequisites

- Docker Desktop running with Linux containers; WSL 2 is the usual Windows backend.
- Git if cloning the repository.
- An internet connection for the first container-image and dependency downloads.

Docker builds Java, Maven, Node, and MySQL dependencies inside containers. Separate installations of those tools are not required for the standard Compose launch.

### 1. Configure the environment

Open PowerShell inside the project folder, where `compose.yaml` is located:

```powershell
Copy-Item .env.example .env
notepad .env
```

If you already have a configured `.env`, edit it rather than overwriting it.

Set private values for:

```dotenv
DB_PASSWORD=replace_with_a_database_password
SERVICE_KEY=replace_with_a_long_random_shared_key
ADMIN_1_PASSWORD=replace_with_the_first_admin_password
ADMIN_2_PASSWORD=replace_with_the_second_admin_password
```

`SERVICE_KEY` is created by the developer, not obtained from an external provider. Compose passes the same value to all three Java services for internal API calls.

Generate a random value in PowerShell if needed:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[System.BitConverter]::ToString($bytes).Replace("-", "").ToLower()
$rng.Dispose()
```

Keep `.env` out of Git. Commit `.env.example` with placeholders so other developers know which values to configure. Administrator passwords are read from the local environment and are not published in this README.

The current Java bootstrap provisions these two administrator identities when their password variables are set:

| Administrator | Login email | Private password setting |
|---|---|---|
| Niharika Kadiyam | `niharikakadiyam1@gmail.com` | `ADMIN_1_PASSWORD` |
| Mahesh Katikireddy | `katikireddymahesh2@gmail.com` | `ADMIN_2_PASSWORD` |

The password value is chosen privately in `.env`. Changing that value later does not reset a password already stored for an existing account.

### 2. Start the stack

```powershell
docker compose up --build -d
docker compose ps
```

Wait for the Java and MySQL services to become healthy, then open:

**http://localhost:8080**

To view startup logs:

```powershell
docker compose logs -f
```

`Ctrl+C` exits the log view; detached containers continue running.

### 3. Test the workflow

1. Sign in with a configured administrator account and confirm the dashboard loads.
2. Register a technician and choose **Electrical** as the specialty.
3. Register a student or staff account.
4. Submit an Electrical request with a precise typed location.
5. Sign in as the assigned technician, start work, add a repair note, and mark the request resolved.
6. Return to the original reporting account and verify the repair, or reject it with a reason.
7. Check the final status and activity history in the admin dashboard.

Fresh local real-data mode contains the configured administrators and no sample requests. Existing databases retain previously saved records. The sample tour does not populate MySQL.

### 4. Stop and restart

```powershell
# Stop containers while retaining database volumes
docker compose down

# Start again
docker compose up -d

# Rebuild after changing application source
docker compose up --build -d
```

Do not use `docker compose down -v` when you want to keep your local database records.

## Where the data is stored

| Database | Contains |
|---|---|
| `campus_directory` | Users, technicians, assets, and login sessions |
| `campus_ticket` | Requests, repair notes, verification data, and request histories |

The MySQL containers use Docker named volumes, so data survives ordinary container stops and rebuilds.

Inspect local accounts without printing password hashes:

```powershell
docker compose exec directory-db mysql -u campus -p campus_directory
```

Enter the `DB_PASSWORD` from your private `.env`, then run:

```sql
SHOW TABLES;
SELECT id, name, email, role FROM campus_users;
exit;
```

Inspect service requests:

```powershell
docker compose exec ticket-db mysql -u campus -p campus_ticket
```

```sql
SHOW TABLES;
SELECT id, title, status, priority FROM service_tickets;
exit;
```

These queries inspect the full local application's MySQL data. A GitHub Pages tour has no MySQL connection.

## Sample tour and GitHub Pages

The sample tour is designed for presentations, portfolio reviews, and demonstrations of the UI workflow.

| Capability | Local Java/MySQL application | GitHub Pages sample showcase |
|---|---|---|
| Account creation | Real local registration | Not available |
| Requests and repair updates | Saved in MySQL | Temporary sample records |
| Role switching | Sign in as the relevant account | Select a sample role |
| Data after refresh | Retained in MySQL | Restored to sample baseline |
| Server required | Yes | No |

Sample identities are `student@gmail.com`, `staff@gmail.com`, `technician@gmail.com`, and `admin@gmail.com`. The displayed sample password is `Demo@123`; selecting a sample role enters directly. These identities are illustrative, not accounts in the real database.

To demonstrate the full cycle, choose Student, report an Electrical issue, switch to Technician to repair it, and switch back to Student to verify it. Admin shows the overall request state. Refreshing or closing the tour discards temporary changes. The Pages-ready edition also provides **Reset tour**.

For the **Pages-ready source package**:

```powershell
npm ci
npm run dev:pages
```

Build its static showcase with:

```powershell
npm run build:pages
```

The output is `dist-pages`. The included GitHub Actions workflow uploads that directory. Enable **Settings → Pages → Source → GitHub Actions** in the repository. Public GitHub Pages hosts the sample frontend, not the Java services or MySQL databases.

If these scripts or the Pages workflow are absent in an older source folder, adding this README alone does not add Pages deployment support. Use the separate Pages-ready source package before following those commands.

## REST API overview

Routes below belong to the local Java application and are available through the gateway under `/api`. Authenticated routes use the session token returned by login. Services enforce ownership and administrator permissions independently of the visible frontend buttons.

| Method | Route | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register a student, staff member, or technician |
| POST | `/api/auth/login` | Sign in and receive an expiring session |
| GET | `/api/auth/me` | Read the current account |
| POST | `/api/auth/logout` | Revoke the current session |
| GET | `/api/users` | List users within the caller's permissions |
| GET | `/api/assets` | List campus assets |
| POST | `/api/assets` | Add an asset as an administrator |
| GET | `/api/technicians` | Read permitted technician profiles |
| PATCH | `/api/technicians/{id}` | Update permitted technician availability |
| GET | `/api/tickets` | List requests visible to the signed-in account |
| GET | `/api/tickets/{id}` | Read a permitted request |
| POST | `/api/tickets` | Report an issue |
| PATCH | `/api/tickets/{id}` | Update a request subject to workflow permissions |
| POST | `/api/tickets/{id}/verify` | Let the original reporter approve or reject a repair |
| GET | `/api/reports` | Read administrator report aggregates |

Passwords are BCrypt-hashed in the Java backend. Session tokens are randomly generated, expire after eight hours, and are stored as hashes server-side. Public registration cannot create administrator accounts.

## Checks

For a frontend source checkout with Node.js installed:

```powershell
npm ci
npm test
npm run build
```

For the Java services with JDK 17+ and Maven installed:

```powershell
cd backend
mvn verify
```

The frontend tests cover priority, assignment, visibility, reporter verification, and admin reporting. The Pages-ready edition also tests sample reset behavior. The screenshot gallery documents actual sample UI states; it does not replace Java integration tests or a complete local end-to-end check.

## Troubleshooting

| Symptom | What to check |
|---|---|
| Docker named-pipe / engine connection error | Open Docker Desktop, wait for the engine, and run `docker info` |
| `registry-1.docker.io: no such host` | Check internet/DNS access and retry `docker pull node:22-alpine` |
| Website not opening | Check `docker compose ps` and confirm the web port is `127.0.0.1:8080` |
| Port 8080 already in use | Change the web mapping to `127.0.0.1:8088:80` and open port 8088 |
| Request stays awaiting assignment | Register an available technician with the matching specialty before creating the test request |
| Repair cannot be closed by a technician | Sign in as the original reporter to verify it |
| Real registration missing on GitHub Pages | Expected: the public showcase uses sample roles only |
| Demo changes disappear | Expected: the tour resets on refresh or closure |

## Current scope and future improvements

CampusCare is an educational project with a working request lifecycle. It does not currently include email/SMS notifications, attachment uploads, password recovery, email verification, pagination, or automated SLA escalation. Technician self-registration is enabled. User approval for technician enrollment, migration-managed database changes, operational monitoring, and additional deployment hardening are future improvements before broader real-campus use.

No license is asserted by this README. Add a `LICENSE` file if the repository owner chooses to grant reuse rights.
