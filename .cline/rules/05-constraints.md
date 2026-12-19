# Project Constraints

## Always

- Do not commit secrets.
- Do not edit generated VDM sources.
- Prefer the smallest change that solves the request.
- Follow existing patterns in Partner and Product modules when adding similar code.

## Never add unless the user explicitly asks in the current message

- Redis or any cache layer
- HANA Cloud configuration or dual datasources
- CDC, Outbox tables, or Kafka
- BPA or CPI integrations
- Extra Maven or npm dependencies that are not required for the task

## When S/4 is unavailable

- Sync endpoints may return ERROR. That is acceptable.
- Continue work on local GET endpoints, UI, and code structure.
- Do not invent mock S/4 servers unless asked.
