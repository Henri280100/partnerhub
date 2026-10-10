package com.example.partnerhub_api.partner.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.partnerhub_api.partner.domain.PartnerEntity;

public interface PartnerRepository extends JpaRepository<PartnerEntity, String> {
    // List<PartnerEntity> findTop50ByOrderByNameAsc();
}