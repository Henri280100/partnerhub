package com.example.partnerhub_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;

import com.example.partnerhub_api.partner.PartnerService;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seedPartners(PartnerService partnerService) {
        return args -> {
            if (partnerService.list(Pageable.unpaged()).isEmpty()) {
                partnerService.upsertPartner("LOCAL-001", "Demo partner", "2", null, null, "Demo Partner", "LOCAL");
            }
        };
    }
}
