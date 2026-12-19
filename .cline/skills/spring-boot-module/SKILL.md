---
name: spring-boot-module
description: Add or extend a Spring Boot domain module (entity, repository, service, controller) following PartnerHub patterns. Use when creating new REST resources, JPA entities, or service layers.
---

# Spring Boot Module Skill

Use this when adding a new domain (example: Sales Order) or extending Partner/Product.

## Steps

1. Create package under `com.example.partnerhub_api.<domain>`.
2. Add:
   - `domain/<Name>Entity.java`
   - `repo/<Name>Repository.java` extending `JpaRepository`
   - `<Name>Service.java` with `list(Pageable)`, `get(id)`, `upsert(...)`
   - `api/<Name>Controller.java` with paginated GET and GET by id
3. Follow pagination rules (size 1–100).
4. If the module is synced from S/4, add a client in `integration/` and a locked method in `SyncService`.
5. Do not add Redis, extra databases, or new infrastructure.

## Entity fields for synced data

- `id` (business key)
- display fields (name, type, etc.)
- `source`
- `lastSyncedAt`

## Controller pattern

```java
@GetMapping
public Page<Entity> list(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "name") String sortBy) {
  int safeSize = Math.min(Math.max(size, 1), 100);
  return service.list(PageRequest.of(page, safeSize, Sort.by(sortBy).ascending()));
}
```
