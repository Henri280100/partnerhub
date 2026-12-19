package com.example.partnerhub_api.api;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.partnerhub_api.partner.PartnerService;
import com.example.partnerhub_api.partner.domain.PartnerEntity;

@RestController
@RequestMapping("/api/partners")
public class PartnerController {

    private final PartnerService partnerService;

    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }

    @GetMapping
    public Page<PartnerEntity> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(required = false) String q) {
        return partnerService.list(PageRequests.of(
                page,
                size,
                sortBy,
                "id",
                "name",
                "category",
                "firstName",
                "lastName",
                "fullName",
                "source",
                "lastSyncedAt"), q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PartnerEntity> get(@PathVariable String id) {
        return partnerService.getPartnerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PartnerEntity> create(@RequestBody PartnerWriteRequest request) {
        PartnerEntity created = partnerService.create(
                request.id(),
                request.name(),
                request.category(),
                request.firstName(),
                request.lastName(),
                request.fullName());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public PartnerEntity update(@PathVariable String id, @RequestBody PartnerWriteRequest request) {
        return partnerService.update(
                id,
                request.id(),
                request.name(),
                request.category(),
                request.firstName(),
                request.lastName(),
                request.fullName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        partnerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}