# PartnerHub Workspace — Project Structure

**Updated:** 2026-11-28

---

## Repository layout

```text
PartnerHub/
├── PROJECT_DESCRIPTION.md
├── PROJECT_STRUCTURE.md
├── docs/
│   └── PartnerHub_Project_Tracker.xlsx
│
├── partnerhub-api/                          # Spring Boot backend
│   ├── pom.xml
│   ├── manifest.yml                         # BTP CF deploy (planned)
│   ├── data/                                # SQLite (filesystem folder)
│   │   └── partnerhub.db
│   ├── .vscode/
│   │   └── launch.json                      # cwd + destinations env
│   └── src/
│       ├── main/
│       │   ├── java/com/example/partnerhub_api/
│       │   │   ├── PartnerhubApiApplication.java
│       │   │   ├── api/                     # REST controllers
│       │   │   │   ├── HealthController
│       │   │   │   ├── PartnerController
│       │   │   │   ├── ProductController
│       │   │   │   └── SyncController
│       │   │   ├── config/                  # CORS, DataSource, SDK
│       │   │   ├── partner/                 # entity, repo, service
│       │   │   ├── product/                 # entity, repo, service
│       │   │   ├── sales/                   # planned
│       │   │   ├── procurement/             # planned (OData V4)
│       │   │   ├── sync/                    # orchestration, locks, status
│       │   │   ├── integration/             # S4*Client classes
│       │   │   └── vdm/                     # GENERATED — do not edit by hand
│       │   │       ├── namespaces/
│       │   │       │   ├── businesspartner/
│       │   │       │   ├── productsrv/
│       │   │       │   └── salesordersrv/
│       │   │       └── services/
│       │   │           ├── DefaultBUSINESSPARTNERService
│       │   │           ├── DefaultPRODUCTSRVService
│       │   │           └── DefaultSALESORDERSRVService
│       │   └── resources/
│       │       ├── application.properties
│       │       ├── serviceNameMappings.properties
│       │       └── edmx/
│       │           ├── API_BUSINESS_PARTNER.edmx
│       │           ├── API_PRODUCT_SRV.edmx
│       │           └── API_SALES_ORDER_SRV.edmx
│       └── test/
│
└── partnerhub-ui/                           # React workspace (planned)
    ├── package.json
    └── src/
        ├── app/                             # shell, home launcher, tabs
        ├── apps/
        │   ├── partners/
        │   ├── products/
        │   ├── sales/
        │   └── sync-center/
        └── shared/
            ├── api/                         # Axios client
            └── ui/
```

---

## Backend packages

| Package | Purpose | Status |
|---------|---------|--------|
| `api` | REST controllers | Active |
| `config` | CORS, DataSource, Cloud SDK | Active |
| `partner` | Partner entity, repository, service | Done |
| `product` | Product entity, repository, service | In progress |
| `sales` | Sales order domain | Planned |
| `procurement` | Purchase order domain (OData V4) | Planned |
| `sync` | Sync orchestration, locks, status | Active |
| `integration` | `S4BusinessPartnerClient`, `S4ProductClient` | Active |
| `vdm` | Generated OData model from EDMX | Generated |

---

## Important path rules

| Path | Rule |
|------|------|
| `partnerhub-api/data/` | **Filesystem folder** for SQLite — not a Java package under `src/main/java` |
| `.../vdm/` | **Generated** by `odata-generator-maven-plugin` — regenerate, do not hand-edit |
| `src/main/resources/edmx/` | Input EDMX files for code generation |
| `serviceNameMappings.properties` | Maps EDMX service names → package/class names |
| `.vscode/launch.json` | Run config: `cwd` + `destinations` env (do not commit API keys) |

Prefer the project outside OneDrive if generate/compile locks persist, e.g.:

```text
C:\Projects\partnerhub\
```

---

## Frontend apps (planned shell)

| App / tile | Responsibility |
|------------|----------------|
| Overview | Health, counts, last sync |
| Partners | List, detail, search |
| Products | List, detail |
| Sales | Orders by partner (later) |
| Sync Center | Run sync, show status, avoid double-run |
| Platform | Ops / health (later) |

Pattern: **Home launcher (tiles)** + **tabs** to switch open apps.

---

## Core API surface

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/health` | Liveness |
| GET | `/api/partners?page&size&sortBy` | Paginated partners (max size 100) |
| GET | `/api/partners/{id}` | Partner detail |
| GET | `/api/products?page&size&sortBy` | Paginated products (max size 100) |
| GET | `/api/products/{id}` | Product detail |
| POST | `/api/sync/partners?destination&top` | Sync partners from S/4 |
| POST | `/api/sync/products?destination&top` | Sync products from S/4 |
| POST | `/api/sync/full?destination&top` | Orchestrated sync |
| GET | `/api/sync/partners/status` | Partner sync status |
| GET | `/api/sync/products/status` | Product sync status |

Sync statuses: `SUCCESS` | `ERROR` | `ALREADY_RUNNING`

---

## Generated OData services (current)

| EDMX | Service class (typical) | Namespace package |
|------|-------------------------|-------------------|
| `API_BUSINESS_PARTNER` | `DefaultBUSINESSPARTNERService` | `businesspartner` |
| `API_PRODUCT_SRV` | `DefaultPRODUCTSRVService` | `productsrv` |
| `API_SALES_ORDER_SRV` | `DefaultSALESORDERSRVService` | `salesordersrv` |

Configured via `serviceNameMappings.properties` and the Maven OData generator plugin.

---

## Build & generate

```bash
cd partnerhub-api
mvn clean generate-sources
mvn spring-boot:run
```

VDM output:

```text
target/generated-sources/odata/com/example/partnerhub_api/vdm/
```

---

## Related documents

| File | Content |
|------|---------|
| `PROJECT_DESCRIPTION.md` | Vision, scope, stack, phases, resume blurb |
| `docs/PartnerHub_Project_Tracker.xlsx` | Phase + work tracking dashboard |
