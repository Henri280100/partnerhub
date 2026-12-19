# React Conventions

## Structure

```
src/
├── app/           shell, layout, home launcher
├── apps/          one folder per app (partners, products, sync-center)
└── shared/api/    axios client
```

## Patterns

- One page component per app for the first version.
- Tabs can be simple React state in the shell.
- Show loading and error states on every data fetch.
- Display raw JSON from sync endpoints so failures are visible.

## API client

- Base URL: `http://localhost:8080`
- Use axios.
- Centralize calls in `shared/api/client.ts`.

## Do not add by default

- Redux, Zustand, React Query (unless asked)
- Auth flows
- Design-system libraries beyond what is already in the project
