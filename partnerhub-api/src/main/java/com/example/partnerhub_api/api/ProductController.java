package com.example.partnerhub_api.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.partnerhub_api.product.ProductService;
import com.example.partnerhub_api.product.domain.ProductEntity;

import jakarta.annotation.Nonnull;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Page<ProductEntity> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return productService.list(
                PageRequest.of(page, safeSize, Sort.by(sortBy).ascending()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductEntity> getProductById(@PathVariable @Nonnull String id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
