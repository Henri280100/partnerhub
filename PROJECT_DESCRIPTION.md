# PartnerHub Workspace — Project Description

**Tagline:** Sync · Persist · Serve · Automate · Integrate  

**Updated:** 2026-11-28

---

## Project name

**PartnerHub Workspace** (short: **PartnerHub**)

Personal / portfolio enterprise learning project built on **SAP BTP patterns**.

---

## One-line summary

Multi-app enterprise workspace that synchronizes selected SAP S/4HANA (sandbox) data into an application database, exposes paginated REST APIs, and is designed to grow toward BTP jobs, HANA, Redis, React UI, BPA, and CPI.

---

## Problem statement

UI and batch jobs should not call S/4 on every read. PartnerHub syncs master and commercial data into an **app-owned database** and serves fast local APIs.

---

## What it does

1. **Sync** Business Partner / Product (later Sales, Purchase Order) from S/4 via Destination + SAP Cloud SDK  
2. **Store** data in SQLite (local) → HANA Cloud (BTP)  
3. **Serve** paginated REST APIs for UI and scheduled jobs  
4. **Optional later:** Job Scheduler, React multi-app shell, BPA approvals, CPI events  

---

## What it is not

- Not a full ERP replacement  
- Not only a single Business Partner CRUD tutorial  
- Does not replace S/4 as system of record for real ERP postings  

---

## SAP scope

| Area | Role |
|------|------|
| Business Partner | Core master data |
| MM Product | Material catalog |
| SD Sales Order | Planned commercial view |
| MM Purchase Order (OData V4) | Planned procurement (V2 deprecated) |
| FI | Light fields only — no full finance process |

---

## Create / manage meaning

| Stage | Meaning |
|-------|---------|
| **v1** | Sync + read + sync control |
| **Later** | Local create/update in hub DB, optional BPA approval, optional experimental S/4 write |
| **Always** | S/4 remains system of record for ERP postings |

---

## Technology

### Backend (current)

- Java 17  
- Spring Boot 3.x  
- Spring Data JPA  
- SAP Cloud SDK 5.x  
- OData VDM generated from EDMX  

### Frontend (target)

- React  
- TypeScript  
- Vite  
- Multi-app shell (tiles + tabs)  

### Data & cloud (phased)

| Concern | Technology |
|---------|------------|
| Local DB | SQLite + Hibernate community dialect |
| Cloud runtime | SAP BTP Cloud Foundry |
| Connectivity | Destination service |
| Jobs | Job Scheduling Service |
| Auth | XSUAA |
| Cloud DB | HANA Cloud |
| Cache | Redis |
| Workflow | Build Process Automation (BPA) |
| Integration | Integration Suite (CPI) |

---

## Design rules

1. **GET** traffic reads the application database only  
2. **S/4** is accessed during **sync** only (manual or scheduled)  
3. **Upsert** by business key (idempotent re-sync)  
4. **Pagination** and **sync locks** on heavy operations  
5. **Secrets** (API key, destinations) via env / `launch.json` — never Git  

---

## Core APIs

| Method | Path |
|--------|------|
| GET | `/api/health` |
| GET | `/api/partners?page&size&sortBy` |
| GET | `/api/partners/{id}` |
| GET | `/api/products?page&size&sortBy` |
| GET | `/api/products/{id}` |
| POST | `/api/sync/partners?destination&top` |
| POST | `/api/sync/products?destination&top` |
| POST | `/api/sync/full?destination&top` |
| GET | `/api/sync/partners/status` |
| GET | `/api/sync/products/status` |

Sync statuses: `SUCCESS` | `ERROR` | `ALREADY_RUNNING`  

Default destination: **S4HANA**  
Sandbox base: `https://sandbox.api.sap.com/s4hanacloud`

---

## Implementation phases

| Phase | Name | Outcome |
|------:|------|---------|
| 1 | Foundation | Health, BP entity, SQLite, BP sync, pagination, locks |
| 2 | Catalog | Product entity, product sync & API, destination stable |
| 3 | Workspace UI | React shell, tiles, tabs, Partners + Sync Center |
| 4 | Products UI | Products app in shell |
| 5 | Sales | Order sync + API + UI tile |
| 6 | Jobs & status | `sync_run` table, async sync, Job Scheduler on BTP |
| 7 | BTP hardening | Deploy, Destination service, XSUAA roles |
| 8 | Data plane | HANA profile, Redis cache |
| 9 | Procurement | Purchase Order OData V4 client + app |
| 10 | BPA | Approval on local create (optional) |
| 11 | CPI | Outbound event after sync (optional) |

**Current focus:** Phase 2 — Product sync + stable DataSource + destination  

---

## CPI and BPA

| Tool | Role in PartnerHub |
|------|--------------------|
| **BPA** | Human workflows (e.g. approve local partner create) |
| **CPI** | System integration (outbound/inbound events after sync) |

Both are **extensions** after core sync, API, and UI work.

---

## Resume blurb

> **PartnerHub Workspace** — Multi-app enterprise workspace built with Spring Boot and React on SAP BTP patterns. Synchronizes Business Partner, Product (MM), and Sales (SD) data from S/4HANA using SAP Cloud SDK and Destination services; persists in an application database with paginated APIs and controlled sync jobs; designed to extend with Job Scheduling, HANA, Redis, XSUAA, Build Process Automation, and SAP Integration Suite (CPI).

---

## Local run (summary)

```bash
cd partnerhub-api
# Ensure data/ folder exists
# Configure destinations in .vscode/launch.json
mvn clean generate-sources
mvn spring-boot:run
```

Smoke checks:

```text
GET  http://localhost:8080/api/health
POST http://localhost:8080/api/sync/partners?destination=S4HANA&top=20
GET  http://localhost:8080/api/partners?page=0&size=20
POST http://localhost:8080/api/sync/products?destination=S4HANA&top=20
GET  http://localhost:8080/api/products?page=0&size=20
```
