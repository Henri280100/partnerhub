# Phase 3 — React Workspace

Implement the React multi-app shell for PartnerHub.

Follow:
- `.cline/rules/` (especially 04-react.md and 05-constraints.md)
- `.cline/skills/react-workspace/SKILL.md`

## Do

1. Scaffold `partnerhub-ui` with Vite React TypeScript if it does not exist.
2. Create shell with Home tiles and tabs: Partners, Products, Sync Center.
3. Partners page: table from `GET /api/partners?page=0&size=20`.
4. Products page: table from `GET /api/products?page=0&size=20`.
5. Sync Center: buttons for partner and product sync; show JSON response.
6. Axios client base URL `http://localhost:8080`.
7. Add minimal CORS on the backend only if the UI is blocked.

## Do not

- Add Redis, HANA, CDC, BPA, CPI, or extra dependencies.
- Call or mock the real S/4 sandbox.
- Add Redux, Zustand, or auth.

## Done when

- `npm run dev` serves the UI.
- Tiles open as tabs.
- List pages show data or a clear empty/error state.
- Sync buttons display the API response.
