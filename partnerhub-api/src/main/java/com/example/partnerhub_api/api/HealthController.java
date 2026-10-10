package com.example.partnerhub_api.api;

import java.time.Instant;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "partnerhub-api", "time", Instant.now().toString());
    }

    @GetMapping("/destination/{name}")
    public Map<String, Object> check(@PathVariable String name) {
        try {
            var d = DestinationAccessor.getDestination(name).asHttp();
            return Map.of(
                    "success", true,
                    "name", name,
                    "url", d.getUri().toString());
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }
}