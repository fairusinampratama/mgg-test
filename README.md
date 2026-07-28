# Customer Appeal Auto-Close

Technical test implementation for a council appeal workflow:

- Spring Boot REST API with two separate H2 in-memory databases.
- React staff intranet page.
- Scheduled sync from public appeal submissions into staff workflow.
- Scheduled auto-close for unanswered appeals after 7 days.

## Run Locally

Backend requires Java 17+ and Maven:

```bash
cd backend
mvn spring-boot:run
```

Frontend requires Node 18+:

```bash
cd frontend
npm install
npm run dev
```

Open the staff page at:

```text
http://localhost:5173
```

The backend runs at:

```text
http://localhost:8080
```

## Docker Option

If Java/Maven are not installed locally:

```bash
docker compose up
```

## Demo Data

The app seeds six public customer appeals on startup. Five are already present in the staff workflow with different statuses and ages. One starts only in the public database so the sync job can copy it into the staff workflow.

One seeded appeal has been awaiting customer response for more than 7 days, so the auto-close job can close it.

## API

Submit a customer appeal. This writes only to `internet_db`:

```bash
curl -X POST http://localhost:8080/appeals \
  -H "Content-Type: application/json" \
  -d '{"customerName":"Test Customer","subject":"Fine dispute","message":"I want to appeal this fine."}'
```

List staff workflow appeals from `intranet_db`:

```bash
curl http://localhost:8080/staff/appeals
```

Post an officer response:

```bash
curl -X POST http://localhost:8080/staff/appeals/1/response \
  -H "Content-Type: application/json" \
  -d '{"response":"Please send supporting evidence within 7 days."}'
```

Manual demo triggers:

```bash
curl -X POST http://localhost:8080/admin/sync
curl -X POST http://localhost:8080/admin/auto-close
```

## Scheduled Jobs

The sync job is configured to run every 5 minutes:

```text
0 */5 * * * *
```

The auto-close job would normally run daily. For this demo it runs every 1 minute, as allowed in the test brief:

```text
0 * * * * *
```

Both jobs log one line for each copied or closed appeal.
