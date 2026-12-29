# Job Application Tracker

A full-stack web application for managing job applications, tracking recruitment progress, recording interview details, and viewing an overview of a user's job search. The project is built with **Spring Boot, Java, React, and MySQL**. It supports user registration and login, password hashing, JWT-based authentication, and user-specific data access.

> **Important project handover note:** This README is intended to be the main project context document. An AI assistant or developer receiving this file should read it first, then inspect the actual source code before changing anything. The source code is the final authority for exact class names, endpoint paths, request fields, and current implementation details.

---

## 1. Project at a glance

| Item | Details |
|---|---|
| Project name | Job Application Tracker |
| Purpose | Organise and track job applications and interviews in one place |
| Frontend | React, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3.4.5 |
| Database | MySQL locally; TiDB Cloud for the hosted database |
| Authentication | JWT bearer tokens; BCrypt password hashing |
| Backend build | Maven |
| Frontend development server | Vite |
| Local backend port | `8080` by default |
| Local frontend port | `5173` by default |
| Repository | https://github.com/Jananishree-G/Job-Application-Tracker |

## 2. What problem does it solve?

Job seekers often apply to several companies at the same time. Details such as the company name, role, application date, current status, interview schedule, and follow-up notes can become difficult to manage across spreadsheets, emails, and messages.

The Job Application Tracker provides one application where a user can:

- Create an account and log in.
- Add and maintain job application records.
- Update an application's recruitment status.
- Record interview details such as date, round, type, and notes.
- View dashboard statistics about their applications.
- Search or filter application records where supported by the UI.
- Access their own records without seeing another user's private records.

The exact feature set and field names should be confirmed against the current frontend and backend source before extending the application.

## 3. Main features

### Account and authentication

- User registration and login.
- Passwords are stored as BCrypt hashes, not as plain text.
- Successful registration/login returns a signed JWT.
- The frontend stores the access token in browser local storage using the key `careertrack_token`.
- API requests send the token in the HTTP header:
  `Authorization: Bearer <token>`.
- Protected backend operations identify the logged-in user from the verified token.
- Invalid, missing, or expired tokens should not be allowed to access protected endpoints.

### Job application management

The application tracks a user's job applications and their recruitment progress. The status values used by the project are:

- `APPLIED`
- `INTERVIEW`
- `OFFER`
- `REJECTED`
- `WITHDRAWN`

Application records are intended to be associated with their owning user. Backend queries and update/delete operations must preserve this ownership rule.

### Interview tracking

Interview information can include:

- Interview date
- Interview round
- Interview type
- Notes

Interview records must remain associated with the correct application and user. Confirm exact entity fields and relationships in the backend model classes.

### Dashboard

The dashboard provides a summary of job-search activity, including application statistics. Confirm the precise cards, calculations, and filters in the current React components and backend endpoints.

---

## 4. Technology stack and what each part does

| Technology | Role in this project |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 3.4.5 | REST API and application framework |
| Spring Web | HTTP endpoints and request/response handling |
| Spring Data JPA | Database persistence and repository layer |
| Hibernate/JPA | Object-relational mapping |
| MySQL | Local relational database |
| TiDB Cloud | Hosted MySQL-compatible database |
| Maven | Backend dependency management and build |
| React | Frontend user interface |
| Vite | Frontend development server and build tool |
| JavaScript | Frontend application logic |
| CSS | Styling and responsive presentation |
| BCrypt | Secure password hashing |
| JJWT 0.12.7 | JWT creation, signing, parsing, and verification |
| Render | Backend hosting |
| Vercel | Frontend hosting |
| Git and GitHub | Version control and source repository |

### High-level architecture

```text
Browser
  |
  | React application (Vite)
  | - Register / Login
  | - Dashboard
  | - Applications
  | - Interviews
  |
  | HTTP requests with Authorization: Bearer <JWT>
  v
Spring Boot REST API (Render when deployed / localhost:8080 locally)
  |
  | Controllers
  | Services
  | Repositories
  | JWT validation and current-user resolution
  v
MySQL locally / TiDB Cloud when deployed
```

The frontend communicates with the backend through HTTP API calls. The backend validates requests, applies business rules, and reads or writes data through the repository layer.

## 5. Authentication and JWT implementation

This project uses **JWT (JSON Web Token) bearer authentication**.

### Registration flow

1. The user submits their name, email, and password through the registration screen.
2. The backend validates the request.
3. The email is normalised and checked for an existing account.
4. The password is hashed using BCrypt.
5. The user is saved in the database.
6. The backend creates and returns a signed JWT along with the user's basic account information.
7. The frontend stores the token under `careertrack_token`.

### Login flow

1. The user submits their email and password.
2. The backend finds the account by email.
3. BCrypt verifies the submitted password against the stored hash.
4. If the credentials are valid, the backend issues a JWT.
5. The frontend stores the token and uses it for subsequent API calls.

### Protected API flow

1. The frontend adds `Authorization: Bearer <token>` to a protected request.
2. The backend extracts the token from the request header.
3. `JwtService` verifies the signature and token expiry.
4. The token subject contains the user's database ID.
5. `CurrentUser` resolves that ID to the user record.
6. The controller/service performs the operation for that authenticated user.

### JWT configuration

The backend reads the signing secret from an environment variable:

```properties
app.jwt.secret=${JWT_SECRET}
```

The implementation uses the JJWT 0.12.7 libraries and HS256 signing. The token lifetime configured in the current implementation is **7 days**.

**Never commit a real JWT secret to GitHub or place it in this README.** Use a strong, randomly generated Base64 secret in each environment. Use a separate secret for local development and production. If the production secret changes, previously issued tokens signed with the old secret will no longer validate.

### Important security rules

- Never store plain-text passwords.
- Never expose `JWT_SECRET`, database passwords, or other credentials in source control.
- Never trust a user ID supplied by the browser to decide whose records to return.
- Resolve the authenticated user from the verified JWT on the backend.
- Ensure list, read, create, update, and delete operations enforce user ownership.
- Return an unauthorised response for missing, invalid, or expired tokens.
- Use HTTPS for deployed frontend/backend communication.

---

## 6. Repository structure

The repository is organised into separate frontend, backend, and database-related areas. The following is a guide; inspect the actual repository for the exact current file list.

```text
Job-Application-Tracker/
|
|-- backend/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/com/example/jobtracker/
|   |   |   |   |-- controller/       # REST API controllers
|   |   |   |   |-- dto/              # Request and response DTOs
|   |   |   |   |-- model/            # JPA entity classes
|   |   |   |   |-- repo/             # Spring Data repositories
|   |   |   |   |-- service/          # Business logic and auth helpers
|   |   |   |   |   |-- JwtService.java
|   |   |   |   |   |-- CurrentUser.java
|   |   |   |   |-- ...
|   |   |   |-- resources/
|   |   |       |-- application.properties
|   |   |-- test/
|   |-- pom.xml
|
|-- frontend/
|   |-- src/
|   |   |-- api.js                    # API client and bearer-token handling
|   |   |-- components/               # Reusable UI components
|   |   |-- pages/                    # Screens/pages (if organised this way)
|   |   |-- ...
|   |-- package.json
|   |-- vite.config.js
|
|-- database/                         # Database scripts or related files
|-- README.md
|-- .gitignore
|
|-- Docker-related files              # Retain if present; see Docker note below
```

### Important backend classes

The JWT-related implementation includes these classes:

- `service/JwtService.java` — creates JWTs and validates/parses signed tokens; extracts the user ID from the token subject.
- `service/CurrentUser.java` — reads the bearer token from an HTTP request and resolves the authenticated user.
- `controller/AuthController.java` — handles registration and login and returns authentication responses.
- `repo/UserRepository.java` — user persistence and account lookup.
- `model/User.java` — user entity.
- `resources/application.properties` — application and environment-based configuration.

The exact package and class structure may evolve. Do not create duplicate classes without first inspecting the existing code.

---

## 7. Local development setup (without Docker)

Docker is **not required** to run the normal local development workflow. The backend can run from IntelliJ IDEA and the frontend from VS Code, using a locally installed MySQL server.

### Prerequisites

Install the following:

1. Git
2. Java JDK 17
3. IntelliJ IDEA
4. Node.js (LTS version recommended)
5. npm (included with Node.js)
6. MySQL Server and optionally MySQL Workbench
7. VS Code

Check versions in PowerShell:

```powershell
java -version
node -v
npm -v
```

The backend project uses Maven. If Maven is not installed separately, IntelliJ IDEA can use its bundled Maven installation.

### Step 1 — Clone the repository

```powershell
git clone https://github.com/Jananishree-G/Job-Application-Tracker.git
cd Job-Application-Tracker
```

### Step 2 — Create the local database

Start the local MySQL server, then run:

```sql
CREATE DATABASE job_tracker;
```

The application uses Spring Data JPA/Hibernate. The current local configuration uses:

```properties
spring.jpa.hibernate.ddl-auto=update
```

This allows Hibernate to update the schema based on the entity mappings. For production systems, use a deliberate database migration strategy rather than relying indefinitely on automatic schema updates.

### Step 3 — Configure backend environment variables

The backend's `application.properties` uses environment variables with local defaults for the database:

```properties
spring.application.name=job-application-tracker
server.port=${APP_PORT:8080}

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/job_tracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.show-sql=false

spring.jackson.serialization.write-dates-as-timestamps=false

app.cors.allowed-origins=${APP_CORS_ALLOWED_ORIGINS:http://localhost:5173,http://127.0.0.1:5173}
app.jwt.secret=${JWT_SECRET}
```

Set the variables in the PowerShell window that will launch Maven or the backend. Replace the example password locally; do not share it or commit it:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/job_tracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_LOCAL_MYSQL_PASSWORD"
$env:JWT_SECRET="YOUR_BASE64_JWT_SECRET"
```

Generate a strong random secret for your own environment. Do not use a sample or publicly shared secret. The secret must decode to a sufficiently long key for HS256.

Environment variables set this way apply only to that PowerShell session. If a new terminal is opened, set them again or configure them securely in the IDE run configuration.

### Step 4 — Run the backend

Open the `backend` folder as a Maven project in IntelliJ IDEA. Set the project SDK and Maven runner JDK to Java 17. Ensure the environment variables above are configured in the Run Configuration, then run the Spring Boot main application class.

Alternatively, from a PowerShell terminal in the `backend` directory, with Java 17, Maven, and the environment variables configured:

```powershell
mvn clean package
java -jar target\job-tracker-0.0.1-SNAPSHOT.jar
```

If `mvn` is not on PATH, use IntelliJ's bundled Maven executable or configure Maven in IntelliJ.

The backend normally starts at:

```text
http://localhost:8080
```

### Step 5 — Run the frontend

Open a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Vite normally serves the frontend at:

```text
http://localhost:5173
```

If the frontend API base URL is configurable through `VITE_API_BASE_URL`, set it to the local backend API base URL before starting Vite:

```powershell
$env:VITE_API_BASE_URL="http://localhost:8080/api"
npm run dev
```

Check `frontend/src/api.js` and the Vite environment configuration to confirm the exact variable name and whether the `/api` suffix is expected. Do not add a second `/api` if the API client already appends it.

### Step 6 — Test the application

1. Open the Vite URL in a browser.
2. Register a test account.
3. Log out and log in again.
4. Add a test job application.
5. Update its status.
6. Add or update interview information if available in the UI.
7. Check dashboard values.
8. Log out and confirm protected screens/API calls require authentication.
9. Register a second test account and confirm it cannot access the first account's records.

Do not test user isolation only through the UI; protected backend endpoints must enforce it too.

---

## 8. Environment variables reference

| Variable | Purpose | Local example / guidance |
|---|---|---|
| `APP_PORT` | Backend HTTP port | `8080` |
| `DB_URL` | JDBC connection URL | Local MySQL `job_tracker` URL |
| `DB_USERNAME` | Database username | Commonly `root` locally |
| `DB_PASSWORD` | Database password | Your own local MySQL password |
| `JWT_SECRET` | Secret used to sign and verify JWTs | Strong random Base64 value; keep private |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed browser origins | `http://localhost:5173,http://127.0.0.1:5173` |
| `VITE_API_BASE_URL` | Frontend API base URL, if used by current API client | `http://localhost:8080/api` locally |

The exact environment-variable names used by the current code should always be checked in `application.properties`, frontend API configuration, and hosting settings before deployment.

---

## 9. Deployment information

### Public application links

| Component | Platform | Link |
|---|---|---|
| Frontend | Vercel | https://job-application-tracker-ecru-mu.vercel.app |
| Backend | Render | https://job-application-tracker-backend-5bm8.onrender.com |
| Source code | GitHub | https://github.com/Jananishree-G/Job-Application-Tracker |
| Database | TiDB Cloud | Managed database; connection details are private and must not be published |

**Deployment status warning:** These are the deployment URLs previously used by the project. They were recorded before the JWT changes described in this README. Do not assume the live deployment already contains the latest JWT implementation. Confirm the latest successful Render and Vercel deployment/build before describing the hosted application as JWT-enabled.

### Deployment architecture

```text
User's browser
    |
    v
Vercel — React frontend
    |
    | HTTPS API requests + JWT bearer token
    v
Render — Spring Boot backend
    |
    | Secure database connection
    v
TiDB Cloud — hosted MySQL-compatible database
```

### Render backend configuration

The Render service should build and run the Spring Boot backend from the `backend` directory (or use the repository-root paths configured in the service).

Set production environment variables in Render's dashboard. Typical values include:

- `DB_URL` — TiDB JDBC URL, including the required connection parameters.
- `DB_USERNAME` — TiDB database username.
- `DB_PASSWORD` — TiDB database password.
- `JWT_SECRET` — a strong production-only Base64 signing secret.
- `APP_CORS_ALLOWED_ORIGINS` — the exact deployed Vercel frontend origin.
- `APP_PORT` — only if required by the Render service configuration; otherwise use the platform-provided port convention supported by the app.

Do not copy production credentials into GitHub, README files, screenshots, or chat messages. Verify the exact TiDB TLS/SSL requirements and JDBC URL in the TiDB connection instructions.

### Vercel frontend configuration

Configure the frontend's API environment variable to point to the Render backend API base URL, for example:

```text
VITE_API_BASE_URL=https://job-application-tracker-backend-5bm8.onrender.com/api
```

Confirm the current `frontend/src/api.js` URL construction before setting this value to avoid duplicating `/api`.

### Deployment checklist after JWT changes

- [ ] Confirm local registration and login return a JWT.
- [ ] Confirm a protected endpoint rejects a request without a token.
- [ ] Confirm a protected endpoint accepts a valid token.
- [ ] Confirm expired, malformed, and tampered tokens are rejected.
- [ ] Confirm user A cannot read or modify user B's records.
- [ ] Set the production `JWT_SECRET` in Render.
- [ ] Set TiDB connection variables in Render.
- [ ] Set the correct Vercel origin in backend CORS configuration.
- [ ] Set the Render API URL in Vercel environment variables.
- [ ] Deploy the backend to Render and verify its health endpoint.
- [ ] Deploy the frontend to Vercel.
- [ ] Test registration, login, application CRUD, interviews, dashboard, logout, and user isolation on the live site.
- [ ] Update this README's deployment status after successful verification.

The backend's `/api/health` endpoint was previously used for a health check. Confirm that it still exists in the current source before relying on it.

---

## 10. Docker support — keep it separate from normal local development

The project has also had a Docker-based setup. Docker is an **optional** way to run the application; it is not required for the IntelliJ + VS Code + local MySQL workflow described above.

Previously used Docker image names:

- `jananishreeg5/job-application-tracker-backend:latest`
- `jananishreeg5/job-application-tracker-frontend:latest`

The Docker setup previously included a MySQL 8 service, backend service, frontend service, and related configuration. The local Docker Compose setup used the database name `job_tracker`, database user `jobtracker`, and frontend port `3000`.

**Maintenance rule:** Do not delete, rename, or casually modify Dockerfiles, `docker-compose.yml`, Nginx configuration, `.dockerignore` files, or Docker-specific environment settings when making changes to the non-Docker workflow. Keep the two run methods compatible. If a code change affects both modes, test both modes where practical.

The Docker setup may have separate environment values and ports from the non-Docker local setup. Inspect `docker-compose.yml` and the Dockerfiles for the current exact values before running it.

---

## 11. API and codebase investigation guide

This README deliberately does not guess every CRUD endpoint path or every JSON field. Those details must be taken from the actual controller and DTO code.

When continuing development, inspect:

- `AuthController.java` and `AuthDtos.java` for registration/login routes and request/response fields.
- Application controller classes and DTOs for application CRUD routes and payloads.
- Interview controller classes and DTOs for interview routes and payloads.
- Dashboard controller/service classes for statistics.
- `CurrentUser.java` and `JwtService.java` for authentication behaviour.
- `frontend/src/api.js` for the frontend's exact API paths, token storage, and request interceptor.
- React page/component files for the current user experience.

Useful local source searches:

```powershell
# From the repository root
Get-ChildItem .\backend\src\main\java -Recurse -Filter *.java
Get-ChildItem .\frontend\src -Recurse -File
```

Do not assume an endpoint exists just because it is mentioned in an old README or chat. Confirm it in the current source.

---

## 12. Troubleshooting

### Backend does not start

- Confirm Java 17 is selected in IntelliJ and Maven.
- Confirm `JWT_SECRET` is set and is valid Base64 key material.
- Confirm MySQL is running.
- Confirm `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` are correct.
- Check the IntelliJ console or terminal for the first meaningful exception.

### MySQL access denied

- Verify the username and password by connecting with MySQL Workbench.
- Make sure the environment variables are set in the same terminal or IDE run configuration that launches the backend.
- Do not assume the local MySQL password is `root`.

### Frontend cannot reach backend

- Confirm the backend is running at port `8080`.
- Confirm `VITE_API_BASE_URL` matches the actual API base URL.
- Confirm CORS allows the frontend origin.
- Restart the Vite development server after changing Vite environment variables.

### Requests return 401 Unauthorized

- Log in again and obtain a fresh token.
- Confirm the frontend sends `Authorization: Bearer <token>`.
- Confirm the backend and frontend are using the same environment's JWT configuration.
- Check whether the token expired or the signing secret changed.
- Never paste a live token or signing secret into a public issue or chat.

### Deployed application fails after a new deployment

- Check Render logs and Vercel build logs.
- Confirm all production environment variables are present.
- Confirm Render can connect to TiDB.
- Confirm Vercel points to the correct Render API URL.
- Confirm backend CORS includes the deployed frontend origin.

---

## 13. Instructions for an AI assistant taking over this project

If this repository and README are provided to a new AI assistant, follow these instructions:

1. Read this entire README before making changes.
2. Inspect the repository structure and the current Git branch/status.
3. Treat the actual source code as authoritative if it differs from this document.
4. Explain the current architecture before proposing major changes.
5. Preserve existing working features and database records.
6. Do not rewrite the application from scratch.
7. Do not remove or damage Docker files or Docker deployment support while working on the non-Docker version.
8. Keep the standard local workflow working: MySQL + IntelliJ IDEA (backend) + VS Code/Vite (frontend), without requiring Docker.
9. Preserve JWT authentication: BCrypt password hashing, signed JWT bearer tokens, token expiry, and backend-side user ownership checks.
10. Never expose or commit secrets. Use environment variables for database credentials and `JWT_SECRET`.
11. Do not change production Render, Vercel, or TiDB settings or trigger deployment without the user's approval.
12. Before claiming a feature works, run the relevant backend tests/build and frontend build, and test the affected user flow where possible.
13. When changing API contracts, update both backend and frontend consistently.
14. Update this README whenever architecture, setup, environment variables, deployment URLs, or major features change.
15. Give the user beginner-friendly, step-by-step instructions and explain which terminal/folder each command should be run in.

### First actions for a new AI assistant

- Check `git status` and the active branch.
- Inspect `backend/pom.xml` and `backend/src/main/resources/application.properties`.
- Inspect all backend controllers, DTOs, entities, repositories, and services.
- Inspect `frontend/package.json`, `frontend/src/api.js`, and the React pages/components.
- Inspect Docker files without changing them.
- Compare the actual implementation with this README and report any differences before editing.

---

## 14. Current project status and handover notes

Known from the project's previous development work:

- The backend uses Spring Boot 3.4.5 and Java 17.
- JJWT 0.12.7 dependencies were added.
- JWT creation/validation is implemented in `JwtService`.
- `AuthController` was updated to issue JWTs during registration and login.
- `CurrentUser` was updated to resolve the user from the bearer token.
- The backend Maven `clean package` completed successfully once with the local environment configured; the recorded test run had one test, with zero failures and zero errors.
- The backend JAR was produced as `backend/target/job-tracker-0.0.1-SNAPSHOT.jar`.
- The successful Maven build confirms compilation and the recorded test result; it does **not**, by itself, prove that every API route, frontend flow, or deployed environment has been tested.
- The existing Render and Vercel links above were recorded before the JWT deployment was verified.
- Docker changes were preserved separately during the JWT branch work; do not discard or overwrite a Git stash without inspecting it.

This section should be updated as soon as local JWT endpoint tests and production redeployment are completed.

---

## 15. Quick reference

| Task | Where |
|---|---|
| Run backend | IntelliJ IDEA, `backend` Maven project |
| Run frontend | VS Code terminal, `frontend` directory |
| Local database | MySQL, schema `job_tracker` |
| Backend local URL | `http://localhost:8080` |
| Frontend local URL | `http://localhost:5173` |
| Frontend deployed URL | https://job-application-tracker-ecru-mu.vercel.app |
| Backend deployed URL | https://job-application-tracker-backend-5bm8.onrender.com |
| GitHub repository | https://github.com/Jananishree-G/Job-Application-Tracker |
| Frontend token key | `careertrack_token` |
| JWT transport | `Authorization: Bearer <token>` |
| JWT secret environment variable | `JWT_SECRET` |

---

**End of project handover documentation.** Keep this file in the repository root as `README.md` and update it whenever the implementation or deployment changes.
