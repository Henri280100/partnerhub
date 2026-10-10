package com.example.partnerhub_api.integration;

import com.example.partnerhub_api.vdm.namespaces.businesspartner.BusinessPartner;
import com.example.partnerhub_api.vdm.services.DefaultBUSINESSPARTNERService;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;
import org.springframework.stereotype.Component;

import java.util.List;

import javax.annotation.Nonnull;

@Component
public class S4BusinessPartnerClient {

    private final DefaultBUSINESSPARTNERService service = new DefaultBUSINESSPARTNERService();

    public List<BusinessPartner> fetchTop(@Nonnull String destinationName, int top) {
        HttpDestination destination = DestinationAccessor
                .getDestination(destinationName)
                .asHttp();

        return service
                .getAllBusinessPartner()
                .select(
                        BusinessPartner.BUSINESS_PARTNER,
                        BusinessPartner.BP_CATEGORY,
                        BusinessPartner.FIRST_NAME,
                        BusinessPartner.LAST_NAME,
                        BusinessPartner.BUSINESS_PARTNER_FULL_NAME)
                .top(top).executeRequest(destination);
    }
}