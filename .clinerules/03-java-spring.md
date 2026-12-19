# Java and Spring Boot Conventions

## Controllers

- Map under `/api/...`
- Return `Page<T>` for lists.
- Use `@RequestParam` defaults for `page`, `size`, `sortBy`.
- Clamp size: `Math.min(Math.max(size, 1), 100)`.

## Services

- `@Service`
- Constructor injection
- `@Transactional` on methods that write

## Entities

- `@Entity` + `@Table`
- `@Id` on business key (String)
- Include `source` and `lastSyncedAt` for synced data

## Sync

- Use `AtomicBoolean` (or equivalent) per sync type.
- If already running, return a map with `"status": "ALREADY_RUNNING"`.
- Cap `top` parameter to 1–100.
- Always clear the lock in `finally`.

## Destinations

- Destination name used by the app: `S4HANA`.
- Configure via environment variable `destinations` (JSON array) or VS Code `launch.json` `env`.
- Do not hardcode API keys in Java source.
