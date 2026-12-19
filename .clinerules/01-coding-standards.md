# Coding Standards

## General

- Prefer clear, small, focused classes and functions.
- Match existing code style in the file you are editing.
- Do not introduce new libraries unless the task requires them.
- Do not add infrastructure (Redis, message queues, extra databases, BPA, CPI) unless the user explicitly asks in the current message.
- Keep secrets out of source control. Never commit API keys, passwords, or destination JSON with real credentials.

## Java / Spring Boot

- Java 17.
- Package base: `com.example.partnerhub_api`.
- Use constructor injection.
- Controllers stay thin; business logic in services.
- Use `@Transactional` on write methods.
- Pagination: cap `size` between 1 and 100.
- Sync operations must be guarded (return `ALREADY_RUNNING` if already in progress).

## React / TypeScript

- Vite + React + TypeScript.
- Prefer plain React state and axios unless the user asks for a state library.
- Keep components small and colocated by feature under `src/apps/`.
- API client lives in `src/shared/api/`.

## Generated code

- Do not hand-edit files under `target/generated-sources/`.
- OData VDM is regenerated with Maven; adapt your code to the generated method and getter names.
