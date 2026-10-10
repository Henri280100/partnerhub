package com.example.partnerhub_api.api;

import com.example.partnerhub_api.sync.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import javax.annotation.Nonnull;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

   @GetMapping("/partners/status")
    public Map<String, Object> partnersStatus() {
        return syncService.partnersStatus();
    }

    @GetMapping("/products/status")
    public Map<String, Object> productsStatus() {
        return syncService.productsStatus();
    }

    @PostMapping("/partners")
    public Map<String, Object> syncPartners(
            @RequestParam(defaultValue = "S4HANA") @Nonnull String destination,
            @RequestParam(defaultValue = "20") int top
    ) {
        return syncService.syncPartners(destination, top);
    }

    @PostMapping("/products")
    public Map<String, Object> syncProducts(
            @RequestParam(defaultValue = "S4HANA") @Nonnull String destination,
            @RequestParam(defaultValue = "20") int top
    ) {
        return syncService.syncProducts(destination, top);
    }

    @PostMapping("/full")
    public Map<String, Object> syncFull(
            @RequestParam(defaultValue = "S4HANA") @Nonnull String destination,
            @RequestParam(defaultValue = "20") int top
    ) {
        return syncService.syncFull(destination, top);
    }
}