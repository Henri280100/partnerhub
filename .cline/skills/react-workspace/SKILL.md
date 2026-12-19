---
name: react-workspace
description: Build or extend the React multi-app shell (tiles, tabs, list pages, API client). Use when working on partnerhub-ui, adding a new app tile, or wiring pages to backend endpoints.
---

# React Workspace Skill

## Layout

```
partnerhub-ui/src/
├── app/ShellLayout.tsx
├── app/HomeLauncher.tsx
├── apps/<feature>/<Feature>Page.tsx
└── shared/api/client.ts
```

## When adding a new app

1. Create `apps/<feature>/<Feature>Page.tsx`.
2. Add a tile in `HomeLauncher`.
3. Register the tab in the shell.
4. Call the backend via the shared axios client.
5. Show loading and error states.

## API client

```ts
import axios from "axios";

export const api = axios.create({
  baseURL: "http://localhost:8080",
});
```

## Sync pages

- Call `POST /api/sync/...`
- Render the JSON response.
- ERROR responses are valid when S/4 is offline.

## Do not

- Add Redux/Zustand unless asked
- Add auth
- Change backend business logic except for CORS if the UI is blocked
