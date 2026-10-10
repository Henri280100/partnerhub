package com.example.partnerhub_api.sync;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Service;

import com.example.partnerhub_api.integration.S4BusinessPartnerClient;
import com.example.partnerhub_api.integration.S4ProductClient;
import com.example.partnerhub_api.partner.PartnerService;
import com.example.partnerhub_api.product.ProductService;
import com.example.partnerhub_api.vdm.namespaces.businesspartner.BusinessPartner;

@Service
public class SyncService {

    private final S4BusinessPartnerClient s4BusinessPartnerClient;
    private final S4ProductClient s4ProductClient;
    private final PartnerService partnerService;
    private final ProductService productService;

    private final AtomicBoolean partnersRunning = new AtomicBoolean(false);
    private final AtomicBoolean productsRunning = new AtomicBoolean(false);

    private volatile String partnersStatus = "IDLE";
    private volatile String productsStatus = "IDLE";

    public SyncService(S4BusinessPartnerClient s4BusinessPartnerClient, S4ProductClient s4ProductClient,
            PartnerService partnerService, ProductService productService) {
        this.s4BusinessPartnerClient = s4BusinessPartnerClient;
        this.s4ProductClient = s4ProductClient;
        this.partnerService = partnerService;
        this.productService = productService;
    }

    public Map<String, Object> partnersStatus() {
        return Map.of("type", "partners", "status", partnersStatus);
    }

    public Map<String, Object> productsStatus() {
        return Map.of("type", "products", "status", productsStatus);
    }

    public Map<String, Object> syncPartners(@Nonnull String destination, int top) {
        if (!partnersRunning.compareAndSet(false, true)) {
            return busy("partners", destination, "Partner sync is already in progress");
        }

        partnersStatus = "RUNNING";
        long start = System.currentTimeMillis();
        int saved = 0;
        int safeTop = Math.min(Math.max(top, 1), 100);

        try {
            List<BusinessPartner> partners = s4BusinessPartnerClient.fetchTop(destination, safeTop);

            for (BusinessPartner bp : partners) {
                String id = bp.getBusinessPartner();
                if (id == null || id.isBlank()) {
                    continue;
                }

                String firstName = bp.getFirstName();
                String lastName = bp.getLastName();
                String fullName = bp.getBusinessPartnerFullName();
                String category = bp.getBPCategory();

                String name = fullName;
                if (name == null || name.isBlank()) {
                    name = ((firstName != null ? firstName : "") + " " +
                            (lastName != null ? lastName : "")).trim();
                }
                if (name.isBlank()) {
                    name = id;
                }

                partnerService.upsertPartner(id, name, category, firstName, lastName, fullName, "S4");
                saved++;
            }

            partnersStatus = "SUCCESS";
            Map<String, Object> result = new HashMap<>();
            result.put("type", "partners");
            result.put("destination", destination);
            result.put("status", "SUCCESS");
            result.put("saved", saved);
            result.put("requestedTop", safeTop);
            result.put("durationMs", System.currentTimeMillis() - start);
            result.put("time", Instant.now().toString());
            return result;

        } catch (Exception e) {
            partnersStatus = "ERROR";
            Map<String, Object> result = new HashMap<>();
            result.put("type", "partners");
            result.put("destination", destination);
            result.put("status", "ERROR");
            result.put("saved", saved);
            result.put("error", e.getMessage());
            result.put("time", Instant.now().toString());
            return result;
        } finally {
            partnersRunning.set(false);
        }
    }

    public Map<String, Object> syncProducts(@Nonnull String destination, int top) {
        if (!productsRunning.compareAndSet(false, true)) {
            return busy("products", destination, "Product sync is already in progress");
        }

        productsStatus = "RUNNING";
        long start = System.currentTimeMillis();
        int saved = 0;
        int safeTop = Math.min(Math.max(top, 1), 100);

        try {
            // Adjust type + getters to your generated Product VDM
            var products = s4ProductClient.fetchTop(destination, safeTop);

            for (var p : products) {
                String id = p.getProduct(); // generated getter
                if (id == null || id.isBlank()) {
                    continue;
                }

                String type = null;
                String groupName = null;
                try {
                    type = p.getProductType();
                } catch (Exception ignored) {
                }
                try {
                    groupName = p.getProductGroup();
                } catch (Exception ignored) {
                }

                // Name often needs description entity; use id for now
                productService.upsertProductEntity(id, id, type, groupName, "S4");
                saved++;
            }

            productsStatus = "SUCCESS";
            Map<String, Object> result = new HashMap<>();
            result.put("type", "products");
            result.put("destination", destination);
            result.put("status", "SUCCESS");
            result.put("saved", saved);
            result.put("requestedTop", safeTop);
            result.put("durationMs", System.currentTimeMillis() - start);
            result.put("time", Instant.now().toString());
            return result;

        } catch (Exception e) {
            productsStatus = "ERROR";
            Map<String, Object> result = new HashMap<>();
            result.put("type", "products");
            result.put("destination", destination);
            result.put("status", "ERROR");
            result.put("saved", saved);
            result.put("error", e.getMessage());
            result.put("time", Instant.now().toString());
            return result;
        } finally {
            productsRunning.set(false);
        }
    }

    public Map<String, Object> syncFull(@Nonnull String destination, int top) {
        Map<String, Object> partners = syncPartners(destination, top);
        Map<String, Object> products = syncProducts(destination, top);

        Map<String, Object> result = new HashMap<>();
        result.put("type", "full");
        result.put("destination", destination);
        result.put("partners", partners);
        result.put("products", products);

        boolean ok = "SUCCESS".equals(partners.get("status"))
                && "SUCCESS".equals(products.get("status"));
        result.put("status", ok ? "SUCCESS" : "PARTIAL_OR_ERROR");
        result.put("time", Instant.now().toString());
        return result;
    }

    private Map<String, Object> busy(String type, String destination, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("type", type);
        result.put("destination", destination);
        result.put("status", "ALREADY_RUNNING");
        result.put("message", message);
        result.put("time", Instant.now().toString());
        return result;

    }
}