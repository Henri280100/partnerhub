package com.example.partnerhub_api.product.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.partnerhub_api.product.domain.ProductEntity;

public interface ProductRepository extends JpaRepository<ProductEntity, String> {
    // List<ProductEntity> findTop50ByOrderByNameAsc();
}
