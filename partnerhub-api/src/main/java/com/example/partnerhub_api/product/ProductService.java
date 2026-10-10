package com.example.partnerhub_api.product;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.partnerhub_api.product.domain.ProductEntity;
import com.example.partnerhub_api.product.repo.ProductRepository;

import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductEntity> list(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Optional<ProductEntity> getProductById(@Nonnull String id) {
        return productRepository.findById(id);
    }

    @Transactional
    public ProductEntity upsertProductEntity(@Nonnull String id, String name, String type, String groupName,
            String source) {
        ProductEntity e = productRepository.findById(id).orElseGet(ProductEntity::new);
        e.setId(id);
        e.setName(name != null ? name : id);
        e.setType(type);
        e.setGroupName(groupName);
        e.setSource(source);
        e.setLastSyncedAt(Instant.now());
        return productRepository.save(e);
    }
}
