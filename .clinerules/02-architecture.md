# Architecture Rules

## System shape

PartnerHub is a modular monolith:

- `partnerhub-api` — Spring Boot backend
- `partnerhub-ui` — React workspace (when present)

## Data flow

- **GET** endpoints read from the application database (SQLite now, PostgreSQL or HANA later via profiles).
- **S/4** is accessed only during **sync** operations via Destination + SAP Cloud SDK.
- Upsert by business key so re-sync is idempotent.

## Package layout (backend)

```
com.example.partnerhub_api
├── api/           REST controllers
├── config/        DataSource, CORS, SDK config
├── partner/       entity, repo, service
├── product/       entity, repo, service
├── sync/          orchestration, locks, status
├── integration/   S4*Client classes
└── vdm/           generated OData model (do not edit)
```

## Database

- Local SQLite file lives at `partnerhub-api/data/partnerhub.db` (filesystem folder, not a Java package).
- Do not put the database file under `src/main/java`.

## What not to add by default

Redis, HANA as a second active database, CDC/Outbox, Kafka, BPA, and CPI are future options.  
Do not implement them unless the user explicitly requests them in the current task.
