# Job Application Tracker

A full-stack job application tracker built with React, Vite, Spring Boot, and MySQL.

## Features
- User registration and login
- BCrypt password hashing
- Database-backed bearer-token authentication (random opaque tokens; not JWT)
- Token expiry after 7 days
- User-specific authorization: users can only access their own applications and interviews
- Create, view, edit, and delete job applications
- Track status: APPLIED, INTERVIEW, OFFER, REJECTED, WITHDRAWN
- Save interview date, round, type, and notes
- Dashboard statistics, search, and filtering

## Requirements
- Java 17 or newer
- Node.js 20.19+ (Node 22 or newer recommended)
- MySQL Server 8+
- IntelliJ IDEA for the backend; VS Code for the frontend

## 1. Create the database
In MySQL Workbench, run:

```sql
CREATE DATABASE job_tracker;
```

## 2. Configure the backend database connection
Open `backend/src/main/resources/application.properties`.

The defaults are:
- URL: `jdbc:mysql://localhost:3306/job_tracker...`
- Username: `root`
- Password: `root`

If your MySQL root password is different, set environment variable `DB_PASSWORD` in the IntelliJ run configuration to your own MySQL password. Do not share that password.

Optional environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `APP_PORT` (default `8080`)
- `APP_CORS_ALLOWED_ORIGINS` (default allows localhost ports 5173 and 127.0.0.1:5173)

## 3. Run the backend
1. Open the `backend` folder as a Maven project in IntelliJ IDEA.
2. Wait for Maven dependency synchronization to finish.
3. Run `src/main/java/com/example/jobtracker/JobTrackerApplication.java`.
4. Keep the backend running.

Backend base URL: `http://localhost:8080`
Health check: `http://localhost:8080/api/health`

## 4. Run the frontend
Open a terminal in the `frontend` folder and run:

```bash
npm install
npm run dev
```

Open the Vite URL, normally `http://localhost:5173`.

If PowerShell blocks `npm.ps1`, use Command Prompt instead and run the same commands.

## 5. First use
1. Register a new account.
2. Log in.
3. Add a job application.
4. Open an application to add interview details.
5. Update its status as your application progresses.

## API overview
- `POST /api/auth/register` — `{ "name": "...", "email": "...", "password": "..." }`
- `POST /api/auth/login` — `{ "email": "...", "password": "..." }`
- `GET /api/applications`
- `POST /api/applications`
- `GET /api/applications/{id}`
- `PUT /api/applications/{id}`
- `DELETE /api/applications/{id}`
- `GET /api/dashboard`
- `POST /api/applications/{id}/interviews`
- `PUT /api/interviews/{id}`
- `DELETE /api/interviews/{id}`

All application and interview endpoints require:

```http
Authorization: Bearer <token>
```

The token is a random UUID stored in MySQL in `auth_tokens`, linked to a user and expiring after seven days. Passwords are stored as BCrypt hashes. Application and interview repository queries enforce ownership by the logged-in user's ID.

## Important architecture note
This clean project intentionally uses one authentication implementation: `User`, `AuthToken`, `AuthTokenRepository`, `CurrentUser`, and the existing `AuthController`. It does not include the experimental duplicate `AppUser` or JWT classes.

## Deployment notes
- Frontend: deploy `frontend`; build command `npm run build`; output directory `dist`.
- Backend: deploy `backend` on a Java 17+ host; build with `mvn clean package`; run the generated JAR.
- Configure a managed MySQL database and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` on the backend host.
- Set `VITE_API_BASE_URL` on the frontend host to the deployed backend URL plus `/api`.
- Set `APP_CORS_ALLOWED_ORIGINS` on the backend to the deployed frontend origin.

## Security notes
Use HTTPS in production, a strong database password, backups, rate limiting, and managed secrets. The included token is an opaque bearer token stored server-side; revoke/logout support can be added as a next improvement. This is a learning/project starter and should receive a security review before production use.
