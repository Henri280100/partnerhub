package com.example.partnerhub_api.api;

public record ProductWriteRequest(
        String id,
        String name,
        String type,
        String groupName) {
}
