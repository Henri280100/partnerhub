package com.example.partnerhub_api.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageRequests {

    public static final int MAX_PAGE_SIZE = 100;

    private PageRequests() {
    }

    public static Pageable of(int page, int size, String sortBy, String... allowedSorts) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String field = "name";
        if (sortBy != null) {
            for (String allowed : allowedSorts) {
                if (allowed.equals(sortBy)) {
                    field = sortBy;
                    break;
                }
            }
        }
        return PageRequest.of(safePage, safeSize, Sort.by(field).ascending());
    }
}
