---
name: odata-client
description: Use SAP Cloud SDK OData VDM clients generated from EDMX. Use when writing S4*Client classes, calling Default*Service, or fixing getter/method names from generated sources.
---

# OData Client Skill

## Generated services

- `DefaultBUSINESSPARTNERService`
- `DefaultPRODUCTSRVService`
- `DefaultSALESORDERSRVService`

Location: `com.example.partnerhub_api.vdm.services`

## Pattern

```java
HttpDestination destination = DestinationAccessor
    .getDestination(destinationName)
    .asHttp();

return service
    .getAllProduct()   // use exact method from generated service
    .top(top)
    .execute(destination);
```

## Rules

1. Open the generated service class and use the real method name.
2. Open the entity class and use the real getters.
3. Never edit files under `target/generated-sources/`.
4. If names change after regeneration, update only your client/sync code.
5. Destination name is `S4HANA` unless the caller passes another name.

## Error handling

- Let sync methods catch exceptions and return a map with `"status": "ERROR"` and the message.
- Do not crash the application on destination or network failures.
