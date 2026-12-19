package com.example.partnerhub_api.product.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.partnerhub_api.product.domain.ProductEntity;

public interface ProductRepository extends JpaRepository<ProductEntity, String> {

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE LOWER(p.id) LIKE :pattern
               OR LOWER(COALESCE(p.name, '')) LIKE :pattern
               OR LOWER(COALESCE(p.type, '')) LIKE :pattern
               OR LOWER(COALESCE(p.groupName, '')) LIKE :pattern
               OR LOWER(COALESCE(p.source, '')) LIKE :pattern
            """)
    Page<ProductEntity> search(@Param("pattern") String pattern, Pageable pageable);
}
