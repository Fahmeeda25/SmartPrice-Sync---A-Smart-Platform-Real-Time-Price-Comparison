package com.pricecomparison.app.service;

import com.pricecomparison.app.config.AppProperties;
import com.pricecomparison.app.entity.PlatformListing;
import com.pricecomparison.app.entity.PriceHistory;
import com.pricecomparison.app.repository.PlatformListingRepository;
import com.pricecomparison.app.repository.PriceHistoryRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Random;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class MarketplaceRefreshService implements CommandLineRunner {
    private final AppProperties appProperties;
    private final AuthService authService;
    private final ExternalProductIngestionService externalProductIngestionService;
    private final LocalDatasetIngestionService localDatasetIngestionService;
    private final ProductGeneratorService productGeneratorService;
    private final PlatformListingRepository platformListingRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final Random random = new Random();

    public MarketplaceRefreshService(
        AppProperties appProperties,
        AuthService authService,
        ExternalProductIngestionService externalProductIngestionService,
        LocalDatasetIngestionService localDatasetIngestionService,
        ProductGeneratorService productGeneratorService,
        PlatformListingRepository platformListingRepository,
        PriceHistoryRepository priceHistoryRepository
    ) {
        this.appProperties = appProperties;
        this.authService = authService;
        this.externalProductIngestionService = externalProductIngestionService;
        this.localDatasetIngestionService = localDatasetIngestionService;
        this.productGeneratorService = productGeneratorService;
        this.platformListingRepository = platformListingRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Override
    public void run(String... args) {
        authService.ensureAdminUser();
        if (appProperties.getIngestion().isEnabled()) {
            externalProductIngestionService.importExternalProducts();
            if (appProperties.getIngestion().isLocalDatasetImportEnabled()) {
                localDatasetIngestionService.importConfiguredFiles();
            }
            productGeneratorService.generateIfNeeded(appProperties.getIngestion().getMinimumProducts());
            productGeneratorService.normalizeListingUrls();
            productGeneratorService.normalizeProductImages();
        }
    }

    @Scheduled(fixedRate = 1800000)
    public void refreshMarketplacePrices() {
        for (PlatformListing listing : platformListingRepository.findAll()) {
            BigDecimal updated = listing.getPrice()
                .multiply(BigDecimal.valueOf(0.95 + (random.nextDouble() * 0.1)))
                .setScale(2, RoundingMode.HALF_UP);
            listing.setPrice(updated);
            listing.setLastUpdated(LocalDateTime.now());
            platformListingRepository.save(listing);

            PriceHistory history = new PriceHistory();
            history.setProduct(listing.getProduct());
            history.setSourceType("ONLINE");
            history.setSourceName(listing.getPlatformName());
            history.setPrice(updated);
            priceHistoryRepository.save(history);
        }
    }
}
