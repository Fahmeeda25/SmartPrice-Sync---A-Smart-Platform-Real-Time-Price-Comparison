package com.pricecomparison.app.service;

import com.pricecomparison.app.dto.ListingDto;
import com.pricecomparison.app.dto.ProductCardDto;
import com.pricecomparison.app.dto.ProductDetailsDto;
import com.pricecomparison.app.dto.StoreAvailabilityDto;
import com.pricecomparison.app.entity.PlatformListing;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.entity.StoreInventory;
import com.pricecomparison.app.repository.PlatformListingRepository;
import com.pricecomparison.app.repository.ProductRepository;
import com.pricecomparison.app.repository.StoreInventoryRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final PlatformListingRepository platformListingRepository;
    private final StoreInventoryRepository storeInventoryRepository;
    private final StoreService storeService;
    private final NotificationService notificationService;

    public ProductService(
        ProductRepository productRepository,
        PlatformListingRepository platformListingRepository,
        StoreInventoryRepository storeInventoryRepository,
        StoreService storeService,
        NotificationService notificationService
    ) {
        this.productRepository = productRepository;
        this.platformListingRepository = platformListingRepository;
        this.storeInventoryRepository = storeInventoryRepository;
        this.storeService = storeService;
        this.notificationService = notificationService;
    }

    public Page<ProductCardDto> findProducts(String query, String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, resolveSort(sortBy));
        return productRepository.search(blankToNull(query), blankToNull(category), blankToNull(brand), minPrice, maxPrice, pageable)
            .map(this::toCardDto);
    }

    public ProductDetailsDto getProductDetails(Long productId, Double lat, Double lng, Authentication authentication) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        List<ListingDto> listings = platformListingRepository.findByProductId(productId).stream()
            .map(this::toListingDto)
            .sorted(Comparator.comparing(ListingDto::price))
            .toList();
        List<StoreAvailabilityDto> nearbyStores = lat != null && lng != null
            ? storeService.findNearbyStores(lat, lng, productId)
            : storeInventoryRepository.findByProductId(productId).stream().limit(8).map(storeService::toStoreAvailabilityDto).toList();
        BestDeal bestDeal = computeBestDeal(product, listings, nearbyStores);
        return new ProductDetailsDto(
            product.getId(),
            product.getSku(),
            product.getName(),
            product.getDescription(),
            product.getCategory(),
            product.getSubCategory(),
            product.getBrand(),
            product.getImageUrl(),
            product.getBasePrice(),
            product.getRating(),
            product.getReviewCount(),
            listings,
            nearbyStores,
            bestDeal.price(),
            bestDeal.source(),
            bestDeal.label(),
            notificationService.isSubscribed(authentication, productId)
        );
    }

    public List<ListingDto> getListings(Long productId) {
        return platformListingRepository.findByProductId(productId).stream().map(this::toListingDto).toList();
    }

    private ProductCardDto toCardDto(Product product) {
        List<ListingDto> listings = getListings(product.getId());
        List<StoreAvailabilityDto> stores = storeInventoryRepository.findByProductId(product.getId()).stream()
            .map(storeService::toStoreAvailabilityDto)
            .toList();
        BestDeal bestDeal = computeBestDeal(product, listings, stores);
        return new ProductCardDto(
            product.getId(),
            product.getSku(),
            product.getName(),
            product.getCategory(),
            product.getSubCategory(),
            product.getBrand(),
            product.getImageUrl(),
            product.getBasePrice(),
            product.getRating(),
            product.getReviewCount(),
            bestDeal.price(),
            bestDeal.source(),
            stores.stream().anyMatch(StoreAvailabilityDto::available)
        );
    }

    private ListingDto toListingDto(PlatformListing listing) {
        return new ListingDto(
            listing.getId(),
            listing.getPlatformName(),
            listing.getPrice(),
            listing.getShippingCost(),
            listing.isInStock(),
            listing.getProductUrl()
        );
    }

    private BestDeal computeBestDeal(Product product, List<ListingDto> listings, List<StoreAvailabilityDto> stores) {
        Optional<BigDecimal> bestOnline = listings.stream()
            .filter(ListingDto::inStock)
            .map(item -> item.price().add(item.shippingCost()))
            .min(BigDecimal::compareTo);
        Optional<BigDecimal> bestOffline = stores.stream()
            .filter(StoreAvailabilityDto::available)
            .map(StoreAvailabilityDto::price)
            .min(BigDecimal::compareTo);

        if (bestOnline.isEmpty() && bestOffline.isEmpty()) {
            return new BestDeal(product.getBasePrice(), "Base price", "Fallback list price");
        }
        if (bestOffline.isPresent() && (bestOnline.isEmpty() || bestOffline.get().compareTo(bestOnline.get()) <= 0)) {
            return new BestDeal(bestOffline.get(), "Nearby Chennai store", "Best offline deal");
        }
        return new BestDeal(bestOnline.orElse(product.getBasePrice()), "Marketplace", "Best online deal");
    }

    private Sort resolveSort(String sortBy) {
        if ("rating".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "rating");
        }
        if ("priceDesc".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "basePrice");
        }
        return Sort.by(Sort.Direction.ASC, "basePrice");
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private record BestDeal(BigDecimal price, String source, String label) {
    }
}
