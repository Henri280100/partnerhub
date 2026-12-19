package com.example.partnerhub_api.partner.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.partnerhub_api.partner.domain.PartnerEntity;

public interface PartnerRepository extends JpaRepository<PartnerEntity, String> {

    @Query("""
            SELECT p FROM PartnerEntity p
            WHERE LOWER(p.id) LIKE :pattern
               OR LOWER(p.name) LIKE :pattern
               OR LOWER(COALESCE(p.fullName, '')) LIKE :pattern
               OR LOWER(COALESCE(p.firstName, '')) LIKE :pattern
               OR LOWER(COALESCE(p.lastName, '')) LIKE :pattern
               OR LOWER(COALESCE(p.source, '')) LIKE :pattern
            """)
    Page<PartnerEntity> search(@Param("pattern") String pattern, Pageable pageable);
}