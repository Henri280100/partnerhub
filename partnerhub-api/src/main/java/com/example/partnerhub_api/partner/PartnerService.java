package com.example.partnerhub_api.partner;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.partnerhub_api.partner.domain.PartnerEntity;
import com.example.partnerhub_api.partner.repo.PartnerRepository;

@Service
public class PartnerService {
    private final PartnerRepository partnerRepository;

    public PartnerService(PartnerRepository partnerRepository) {
        this.partnerRepository = partnerRepository;
    }

    public Page<PartnerEntity> list(Pageable pageable) {
        return partnerRepository.findAll(pageable);
    }

    public Optional<PartnerEntity> getPartnerById(String id) {
        return partnerRepository.findById(id);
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
}
