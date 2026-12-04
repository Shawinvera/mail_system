# MailFlow

MailFlow is an Angular email dashboard and Spring Boot API prototype. The frontend and backend currently use matching sample data; Google/Gmail integration, authentication, and actual email sending are not implemented.

## Frontend

```powershell
npm.cmd install
npm.cmd start
```

Open the local URL printed by Angular CLI (usually `http://localhost:4200`).
The Angular app expects the API at `http://localhost:8080/api`. Its message, overview, and job tracker data are loaded through HTTP; only compose sending remains demo-only.

## Backend

The API starts by default with a local file-based H2 database, so PostgreSQL is not required for frontend development:

```powershell
cd backend
mvn.cmd spring-boot:run
```

To run against PostgreSQL, start Docker from the repository root:

```powershell
docker compose up -d postgres
cd backend
$env:SPRING_PROFILES_ACTIVE="postgres"
mvn.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. Database settings can be overridden with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The checked-in database credentials are for local development only.

### API endpoints

- `GET /api/overview` — inbox and job tracker counts
- `GET /api/categories` — available categories and message counts
- `GET /api/emails` — list emails; supports `category`, `unread`, `starred`, and `search` query parameters
- `GET /api/emails/{id}` — read a message
- `PATCH /api/emails/{id}/read` — mark it as read
- `PATCH /api/emails/{id}/star` — set starred state with `{"starred": true}`
- `GET /api/job-applications` — list applications; optionally filter by `status`

The API seeds sample emails and job applications on an empty database. Seed data can be disabled with `DEMO_DATA_ENABLED=false`.

## Verify

```powershell
npm.cmd test -- --watch=false
npm.cmd run build
cd backend
mvn.cmd test
```
