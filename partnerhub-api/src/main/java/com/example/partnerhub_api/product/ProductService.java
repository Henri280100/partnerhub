package com.example.partnerhub_api.product;

import java.time.Instant;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.partnerhub_api.product.domain.ProductEntity;
import com.example.partnerhub_api.product.repo.ProductRepository;

import jakarta.annotation.Nonnull;

@Service
public class ProductService {
    private static final int MAX_ID_LENGTH = 40;
    private static final String LOCAL_SOURCE = "LOCAL";

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductEntity> list(Pageable pageable, String q) {
        if (q == null || q.isBlank()) {
            return productRepository.findAll(pageable);
        }
        return productRepository.search(likePattern(q), pageable);
    }

    public Optional<ProductEntity> getProductById(@Nonnull String id) {
        return productRepository.findById(id);
    }

    @Transactional
    public ProductEntity create(String id, String name, String type, String groupName) {
        String businessId = requireId(id);
        if (productRepository.existsById(businessId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product already exists");
        }
        ProductEntity product = new ProductEntity();
        product.setId(businessId);
        apply(product, name, type, groupName);
        product.setSource(LOCAL_SOURCE);
        product.setLastSyncedAt(Instant.now());
        return save(product, "Product already exists");
    }

    @Transactional
    public ProductEntity update(String id, String bodyId, String name, String type, String groupName) {
        String businessId = requireId(id);
        if (bodyId != null && !bodyId.isBlank() && !businessId.equals(bodyId.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Path id does not match body id");
        }
        ProductEntity product = productRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        apply(product, name, type, groupName);
        if (product.getSource() == null || product.getSource().isBlank()) {
            product.setSource(LOCAL_SOURCE);
        }
        product.setLastSyncedAt(Instant.now());
        return save(product, "Product could not be saved");
    }

    @Transactional
    public void delete(String id) {
        if (id == null || !productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        productRepository.deleteById(id);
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

    private void apply(ProductEntity product, String name, String type, String groupName) {
        product.setName(requireName(name));
        product.setType(optional(type, 40, "Type"));
        product.setGroupName(optional(groupName, 40, "Group"));
    }

    private ProductEntity save(ProductEntity product, String conflictMessage) {
        try {
            return productRepository.save(product);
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be 40 characters or fewer");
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

    private static String optional(String value, int max, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must be " + max + " characters or fewer");
        }
        return trimmed;
    }

    private static String likePattern(String q) {
        return "%" + q.trim().toLowerCase() + "%";
    }
}
