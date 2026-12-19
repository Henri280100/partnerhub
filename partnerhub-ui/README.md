# PartnerHub UI

React + TypeScript workspace for the local PartnerHub API.

## Run

Backend, from `partnerhub-api`:

```powershell
.\mvnw.cmd spring-boot:run
```

Frontend, from `partnerhub-ui`:

```powershell
npm install
npm run dev
```

- UI: http://localhost:5173
- API: http://localhost:8080

Partners and Products manage the local SQLite catalog: list, search, create, edit, and delete. Sync Center calls S/4 and returns `ERROR` while the sandbox is offline. Local edits are not written back to S/4.

## Notes

The React Compiler plugin from the Vite template is still enabled.
