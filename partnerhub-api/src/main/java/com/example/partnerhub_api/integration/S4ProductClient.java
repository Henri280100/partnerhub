package com.example.partnerhub_api.integration;

import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Component;

import com.example.partnerhub_api.vdm.namespaces.productsrv.Product;
import com.example.partnerhub_api.vdm.services.DefaultPRODUCTSRVService;
import com.sap.cloud.sdk.cloudplatform.connectivity.DestinationAccessor;
import com.sap.cloud.sdk.cloudplatform.connectivity.HttpDestination;

@Component
public class S4ProductClient {
    private final DefaultPRODUCTSRVService service = new DefaultPRODUCTSRVService();

    public List<Product> fetchTop(@Nonnull String destinationName, int top) {
        HttpDestination destination = DestinationAccessor
                .getDestination(destinationName)
                .asHttp();

        return service.getAllProduct() // exact method name from generated code
                .top(top)
                .executeRequest(destination);
    }
}
