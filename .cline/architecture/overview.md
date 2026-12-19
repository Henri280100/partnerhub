# PartnerHub Architecture Overview

## Purpose

Application-owned hub that syncs selected SAP S/4HANA data and serves it through REST APIs and a React workspace.

## Components

| Component | Role |
|-----------|------|
| partnerhub-api | Spring Boot, JPA, Cloud SDK |
| partnerhub-ui | React + TypeScript workspace |
| SQLite (`data/partnerhub.db`) | Local application database |
| Destination `S4HANA` | Connectivity to sandbox APIs |
| Generated VDM | Typed OData clients from EDMX |

## Request paths

```text
UI / Postman
    │
    ├─ GET /api/*          → JPA → SQLite
    └─ POST /api/sync/*    → Cloud SDK → Destination → S/4
                              → upsert into SQLite
```

## Boundaries

- Generated code is not hand-edited.
- Secrets stay in env / launch config.
- Extra infrastructure (Redis, second DB, CDC, BPA, CPI) is out of scope unless explicitly requested.

## Related docs

Full mechanism notes (optional reading): `docs/architecture/` in the repo.
