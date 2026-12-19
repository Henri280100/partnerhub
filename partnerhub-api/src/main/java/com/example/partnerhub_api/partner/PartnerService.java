package com.example.partnerhub_api.partner;

import java.time.Instant;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.partnerhub_api.partner.domain.PartnerEntity;
import com.example.partnerhub_api.partner.repo.PartnerRepository;

@Service
public class PartnerService {
    private static final int MAX_ID_LENGTH = 10;
    private static final String LOCAL_SOURCE = "LOCAL";

    private final PartnerRepository partnerRepository;

    public PartnerService(PartnerRepository partnerRepository) {
        this.partnerRepository = partnerRepository;
    }

    public Page<PartnerEntity> list(Pageable pageable, String q) {
        if (q == null || q.isBlank()) {
            return partnerRepository.findAll(pageable);
        }
        return partnerRepository.search(likePattern(q), pageable);
    }

    public Optional<PartnerEntity> getPartnerById(String id) {
        return partnerRepository.findById(id);
    }

    @Transactional
    public PartnerEntity create(
            String id,
            String name,
            String category,
            String firstName,
            String lastName,
            String fullName) {
        String businessId = requireId(id);
        if (partnerRepository.existsById(businessId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Partner already exists");
        }
        PartnerEntity partner = new PartnerEntity();
        partner.setId(businessId);
        apply(partner, name, category, firstName, lastName, fullName);
        partner.setSource(LOCAL_SOURCE);
        partner.setLastSyncedAt(Instant.now());
        return save(partner, "Partner already exists");
    }

    @Transactional
    public PartnerEntity update(
            String id,
            String bodyId,
            String name,
            String category,
            String firstName,
            String lastName,
            String fullName) {
        String businessId = requireId(id);
        if (bodyId != null && !bodyId.isBlank() && !businessId.equals(bodyId.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Path id does not match body id");
        }
        PartnerEntity partner = partnerRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));
        apply(partner, name, category, firstName, lastName, fullName);
        if (partner.getSource() == null || partner.getSource().isBlank()) {
            partner.setSource(LOCAL_SOURCE);
        }
        partner.setLastSyncedAt(Instant.now());
        return save(partner, "Partner could not be saved");
    }

    @Transactional
    public void delete(String id) {
        if (id == null || !partnerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found");
        }
        partnerRepository.deleteById(id);
    }

    @Transactional
    public PartnerEntity upsertPartner(String id, String name, String category, String firstName, String lastName,
            String fullName, String source) {
        PartnerEntity partner = partnerRepository.findById(id).orElseGet(PartnerEntity::new);
        partner.setId(id);
        partner.setName(name != null ? name : (fullName != null ? fullName : id));
        partner.setCategory(category);
        partner.setFirstName(firstName);
        partner.setLastName(lastName);
        partner.setFullName(fullName);
        partner.setSource(source);
        partner.setLastSyncedAt(Instant.now());
        return partnerRepository.save(partner);
    }

    private void apply(
            PartnerEntity partner,
            String name,
            String category,
            String firstName,
            String lastName,
            String fullName) {
        partner.setName(requireName(name));
        partner.setCategory(normalizeCategory(category));
        partner.setFirstName(blankToNull(firstName));
        partner.setLastName(blankToNull(lastName));
        partner.setFullName(blankToNull(fullName));
    }

    private PartnerEntity save(PartnerEntity partner, String conflictMessage) {
        try {
            return partnerRepository.save(partner);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, conflictMessage);
        }
    }

    private static String requireId(String id) {
        String value = id == null ? "" : id.trim();
        if (value.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID is required");
        }
        if (value.length() > MAX_ID_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be 10 characters or fewer");
        }
        if (!value.matches("[A-Za-z0-9_-]+")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "ID may only contain letters, numbers, hyphens, and underscores");
        }
        return value;
    }

    private static String requireName(String name) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (value.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must be 255 characters or fewer");
        }
        return value;
    }

    private static String normalizeCategory(String category) {
        String value = blankToNull(category);
        if (value == null) {
            return null;
        }
        if (!"1".equals(value) && !"2".equals(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Category must be 1 (person) or 2 (organization)");
        }
        return value;
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field must be 255 characters or fewer");
        }
        return trimmed;
    }

    private static String likePattern(String q) {
        return "%" + q.trim().toLowerCase() + "%";
    }
}
