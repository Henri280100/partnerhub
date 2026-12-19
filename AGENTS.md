# PartnerHub

Spring Boot + SAP Cloud SDK hub with a React workspace.

## Stack

- Java 17, Spring Boot 3, Spring Data JPA
- SAP Cloud SDK 5 (OData VDM from EDMX)
- SQLite (local)
- React + TypeScript + Vite (UI)

## Rules for agents

- Follow `.cline/rules/` for coding standards and architecture.
- Use skills in `.cline/skills/` when adding modules, UI apps, or OData clients.
- Do not add Redis, HANA, CDC, BPA, or CPI unless explicitly asked.
- Do not edit generated VDM sources.
- GET reads the app database; S/4 is only used during sync.

## Layout

```
partnerhub-api/     Spring Boot
partnerhub-ui/      React (when present)
.cline/             rules, skills, architecture
docs/architecture/  optional deep-dive notes
```
