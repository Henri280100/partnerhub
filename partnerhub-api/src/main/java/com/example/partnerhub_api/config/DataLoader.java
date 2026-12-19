package com.example.partnerhub_api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import com.example.partnerhub_api.partner.PartnerService;
import com.example.partnerhub_api.product.ProductService;

@Configuration
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final PartnerService partnerService;
    private final ProductService productService;

    public DataLoader(PartnerService partnerService, ProductService productService) {
        this.partnerService = partnerService;
        this.productService = productService;
    }

    @Override
    public void run(String... args) {
        int inserted = 0;
        inserted += seedPartner("LOCAL-001", "Alpine Industrial", "2", null, null, "Alpine Industrial GmbH");
        inserted += seedPartner("LOCAL-002", "Northwind Trading", "2", null, null, "Northwind Trading Co.");
        inserted += seedPartner("LOCAL-003", "Ada Chen", "1", "Ada", "Chen", "Ada Chen");
        inserted += seedProduct("LOCAL-P1", "Bearing Kit 6204", "FERT", "GRP1");
        inserted += seedProduct("LOCAL-P2", "Steel Coil S355", "HALB", "RAW");
        inserted += seedProduct("LOCAL-P3", "Inspection Service", "DIEN", "SRV");
        if (inserted > 0) {
            log.info("Inserted {} local seed rows", inserted);
        }
    }

    private int seedPartner(
            String id,
            String name,
            String category,
            String firstName,
            String lastName,
            String fullName) {
        if (partnerService.getPartnerById(id).isPresent()) {
            return 0;
        }
        partnerService.upsertPartner(id, name, category, firstName, lastName, fullName, "LOCAL");
        return 1;
    }

    private int seedProduct(String id, String name, String type, String groupName) {
        if (productService.getProductById(id).isPresent()) {
            return 0;
        }
        productService.upsertProductEntity(id, name, type, groupName, "LOCAL");
        return 1;
    }
}
