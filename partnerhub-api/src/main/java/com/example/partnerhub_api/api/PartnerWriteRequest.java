package com.example.partnerhub_api.api;

public record PartnerWriteRequest(
        String id,
        String name,
        String category,
        String firstName,
        String lastName,
        String fullName) {
}
