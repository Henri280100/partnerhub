# PartnerHub Workspace

**Multi-app enterprise workspace on SAP BTP patterns**  
*Sync · Persist · Serve · Automate · Integrate*

PartnerHub Workspace is a portfolio-scale learning project: a Spring Boot backend and a React multi-app console that synchronize selected SAP S/4HANA (sandbox) data into an application database, expose operational APIs, and grow toward jobs, caching, approvals (BPA), and integration (CPI).

It is **not** a full ERP replacement. It is an **application-owned hub** around Business Partner, Materials Management (MM), and Sales & Distribution (SD), with a shell UI similar to an enterprise “My Home” launcher.

---

## Vision

One product. Many apps. Progressive technology depth.

```text
React Workspace (tiles + tabs)
├── Overview
├── Partners          (BP master data)
├── Products          (MM)
├── Sales             (SD orders)
├── Procurement       (PO – OData V4 later)
├── Sync & Jobs
├── Approvals         (BPA – later)
├── Integration       (CPI – later)
└── Platform          (health, cache, metrics)
         │
         ▼
Spring Boot modular API
         │
    ┌────┴────┬─────────┬──────────┬─────────┐
    ▼         ▼         ▼          ▼         ▼
Destination  DB      Redis     Job Sched.  XSUAA
→ S/4 APIs  SQLite→  (later)   (BTP)      (later)
            HANA
```

---

## What the project does

| Does | Does not |
|------|----------|
| **Sync** data from S/4 sandbox via Destination + Cloud SDK | Replace S/4HANA |
| **Store** data in app DB (SQLite local → HANA on BTP) | Run full FI payment / MRP processes |
| **Serve** paginated REST APIs for UI and jobs | Guarantee full write-back of all entities to sandbox |
| **Manage** hub data, sync status, operational views | Be only a single BP CRUD tutorial |
| **Extend** with BPA (people) and CPI (systems) | Require CPI/BPA on day one |

**Design rule:** UI and most GET traffic read the **app database**. S/4 is accessed during **sync** (manual or scheduled).

---

## Business scope by module

| App / domain | SAP area | Capability |
|--------------|----------|------------|
| **Partners** | Business Partner | Sync & list BP; person vs organization; foundation for 360 |
| **Products** | MM | Sync & list product master |
| **Sales** | SD | Sales orders linked to partners / materials |
| **Procurement** | MM | Purchase orders (OData V4 API; V2 deprecated) |
| **Sync & Jobs** | Cross-cutting | Triggers, locks, status, later Job Scheduling Service |
| **Approvals** | Process | BPA workflows (e.g. approve local partner create) |
| **Integration** | Cross-system | CPI iFlows for outbound/inbound events |
| **Platform** | Ops | Health, config, Redis, metrics, security |

### Create / manage meaning

- **v1:** sync + read + operational sync control  
- **Later:** local create/update in hub DB, optional approval, optional experiment with S/4 write  
- **S/4** remains system of record for real ERP postings  

---

## Repository layout

```text
PartnerHub/
├── PROJECT_DESCRIPTION.md          # this file
├── partnerhub-api/                 # Spring Boot backend
│   ├── src/main/java/.../
│   │   ├── api/
│   │   ├── config/
│   │   ├── partner/
│   │   ├── product/
│   │   ├── sales/                  # planned
│   │   ├── procurement/            # planned
│   │   ├── sync/
│   │   ├── integration/            # S/4 clients; later CPI hooks
│   │   └── platform/               # health, cache helpers
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── edmx/                   # OData metadata for generation
│   ├── pom.xml
│   └── manifest.yml
└── partnerhub-ui/                  # React + TypeScript workspace
    ├── src/app/                    # shell, home launcher, tabs
    ├── src/apps/                   # partners, products, sync-center, …
    └── src/shared/                 # api client, types, UI kit
```

---

## Backend API (core)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/health` | Liveness / platform |
| GET | `/api/partners?page&size&sortBy` | Paginated partners |
| GET | `/api/partners/{id}` | Partner detail |
| GET | `/api/products?page&size&sortBy` | Paginated products |
| GET | `/api/products/{id}` | Product detail |
| POST | `/api/sync/partners?destination&top` | Sync partners from S/4 |
| POST | `/api/sync/products?destination&top` | Sync products from S/4 |
| POST | `/api/sync/full?destination&top` | Orchestrated sync |
| GET | `/api/sync/partners/status` | RUNNING / IDLE / … |
| GET | `/api/sync/products/status` | RUNNING / IDLE / … |

Sync responses: `SUCCESS` | `ERROR` | `ALREADY_RUNNING`.

Further modules (orders, procurement) follow the same list/detail/sync pattern.

---

## Frontend (Workspace)

Shell inspired by enterprise home screens:

- **Home launcher** — tiles per app  
- **Tabs** — switch between open apps  
- **Each app** — own routes and features  

| Tile | Functions |
|------|-----------|
| Overview | Health, counts, last sync |
| Partners | Search, list, detail |
| Products | List, detail |
| Sales | Orders by partner (when API ready) |
| Sync Center | Run sync, status, prevent double-run UX |
| Platform | Ops info (later) |

---

## Technology stack

### Current / in progress

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| API | Spring Boot 3.3.x, Spring Web, Validation |
| Persistence | Spring Data JPA, Hibernate |
| Local DB | SQLite + Hibernate community dialect |
| SAP | Cloud SDK 5.x, OData VDM (EDMX generator) |
| Connectivity | Destination (`S4HANA` → sandbox + APIKey) |
| Build | Maven |

### Frontend target

| Layer | Technology |
|-------|------------|
| UI | React, TypeScript, Vite |
| Routing | React Router (shell + app routes) |
| HTTP | Axios |
| Later | React Query for server state |

### Platform target (phased)

| Capability | Technology |
|------------|------------|
| Cloud runtime | SAP BTP Cloud Foundry |
| Auth | XSUAA |
| Jobs | SAP Job Scheduling Service |
| DB (cloud) | SAP HANA Cloud |
| Cache | Redis |
| API docs | OpenAPI / Swagger |
| Workflow | SAP Build Process Automation (BPA) |
| Integration | SAP Integration Suite (CPI) |
| Observability | Actuator, structured logging |

---

## SAP APIs (reference)

| API | Use | Notes |
|-----|-----|--------|
| `API_BUSINESS_PARTNER` | Partners | OData V2; EDMX generated |
| `API_PRODUCT_SRV` | Products (MM) | OData V2 |
| `API_SALES_ORDER_SRV` | Sales (SD) | OData V2 |
| Purchase Order OData V4 | Procurement | Prefer V4; V2 deprecated |

Sandbox base: `https://sandbox.api.sap.com/s4hanacloud`  
API key via Destination additional property `URL.headers.APIKey`.

---

## Architecture principles

1. **Modular monolith first** — packages by domain; split only if needed later  
2. **Sync vs serve** — S/4 for sync; DB for read APIs  
3. **Safe operations** — pagination, max page size, sync locks, capped `$top`  
4. **Idempotent upsert** — re-sync updates by business key  
5. **Secrets outside Git** — API keys in env / IDE launch config  
6. **Phase gate** — each phase is demoable alone  

---

## Implementation roadmap

| Phase | Outcome | New learning |
|-------|---------|--------------|
| **1 – Foundation** | Health, BP entity, SQLite, BP sync, pagination, sync lock | Spring, JPA, Cloud SDK, Destination |
| **2 – Catalog** | Product entity, product sync & API | Second OData service |
| **3 – Workspace UI** | React shell, tiles, tabs, Partners + Sync Center | React, TS, multi-app UX |
| **4 – Products UI** | Products app in shell | — |
| **5 – Sales** | Order sync + API + UI tile | SD, relations in DB |
| **6 – Jobs & status** | `sync_run` table, async sync, Job Scheduler on BTP | Batch patterns |
| **7 – BTP hardening** | Deploy, Destination service, XSUAA roles | BTP ops |
| **8 – Data plane** | HANA profile, Redis cache | Cloud DB + cache |
| **9 – Procurement** | PO V4 client + app | OData V4 |
| **10 – BPA** | Approval on local create | Process automation |
| **11 – CPI** | Outbound event after sync | Integration Suite |

---

## Local development (summary)

```bash
cd partnerhub-api
mvn clean generate-sources
# set destinations env (or VS Code launch.json)
mvn spring-boot:run
```

Typical checks:

```text
GET  /api/health
POST /api/sync/partners?destination=S4HANA&top=20
GET  /api/partners?page=0&size=20
POST /api/sync/products?destination=S4HANA&top=20
GET  /api/products?page=0&size=20
```

---

## CPI and BPA in this project

| Tool | Role |
|------|------|
| **BPA** | Human workflows (approve partner create, data quality tasks) |
| **CPI** | System integration (notify external systems after sync, inbound upsert via iFlow) |

Both are **extensions** after core sync + API + UI work—not prerequisites.

---

## Resume blurb

> **PartnerHub Workspace** — Multi-app enterprise workspace built with Spring Boot and React on SAP BTP patterns. Synchronizes Business Partner, Product (MM), and Sales (SD) data from S/4HANA using SAP Cloud SDK and Destination services; persists in an application database with paginated APIs and controlled sync jobs; designed to extend with Job Scheduling, HANA, Redis, XSUAA, Build Process Automation, and SAP Integration Suite (CPI).

---

## Current status (living section)

Update as you ship:

- [x] API skeleton  
- [x] SQLite + JPA  
- [x] BP OData VDM + sync  
- [ ] Product module stabilized (destination + sync)  
- [ ] Pagination + sync lock applied to all resources  
- [ ] React workspace shell  
- [ ] Sales module  
- [ ] BTP deploy + Job Scheduler  
- [ ] HANA / Redis / XSUAA  
- [ ] BPA / CPI  

---

## License

Choose when publishing (e.g. MIT or private portfolio).
