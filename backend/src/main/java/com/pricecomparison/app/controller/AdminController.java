package com.pricecomparison.app.controller;

import com.pricecomparison.app.service.ExternalProductIngestionService;
import com.pricecomparison.app.service.LocalDatasetIngestionService;
import com.pricecomparison.app.service.ProductGeneratorService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ExternalProductIngestionService externalProductIngestionService;
    private final LocalDatasetIngestionService localDatasetIngestionService;
    private final ProductGeneratorService productGeneratorService;

    public AdminController(
        ExternalProductIngestionService externalProductIngestionService,
        LocalDatasetIngestionService localDatasetIngestionService,
        ProductGeneratorService productGeneratorService
    ) {
        this.externalProductIngestionService = externalProductIngestionService;
        this.localDatasetIngestionService = localDatasetIngestionService;
        this.productGeneratorService = productGeneratorService;
    }

    @PostMapping("/load-products")
    public Map<String, Object> loadProducts(
        @RequestParam(defaultValue = "1000") int targetCount,
        @RequestParam(defaultValue = "false") boolean includeLocalFiles
    ) {
        int imported = externalProductIngestionService.importExternalProducts();
        Map<String, Integer> localImportCounts = includeLocalFiles ? localDatasetIngestionService.importConfiguredFiles() : Map.of();
        int total = productGeneratorService.generateIfNeeded(targetCount);
        return Map.of("status", "ok", "importedCountAfterExternal", imported, "localImportCounts", localImportCounts, "totalProducts", total);
    }

    @PostMapping("/load-products/local-files")
    public Map<String, Object> loadProductsFromLocalFiles() {
        Map<String, Integer> imported = localDatasetIngestionService.importConfiguredFiles();
        return Map.of("status", "ok", "localImportCounts", imported, "totalProducts", productGeneratorService.generateIfNeeded(1000));
    }
}
