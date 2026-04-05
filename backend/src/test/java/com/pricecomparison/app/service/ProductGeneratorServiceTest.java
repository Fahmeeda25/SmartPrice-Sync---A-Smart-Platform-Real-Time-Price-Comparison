package com.pricecomparison.app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.pricecomparison.app.repository.OfflineStoreRepository;
import com.pricecomparison.app.repository.PlatformListingRepository;
import com.pricecomparison.app.repository.PriceHistoryRepository;
import com.pricecomparison.app.repository.ProductRepository;
import com.pricecomparison.app.repository.StoreInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProductGeneratorServiceTest {

    private ProductGeneratorService productGeneratorService;

    @BeforeEach
    void setUp() {
        ProductRepository productRepository = mock(ProductRepository.class);
        PlatformListingRepository platformListingRepository = mock(PlatformListingRepository.class);
        OfflineStoreRepository offlineStoreRepository = mock(OfflineStoreRepository.class);
        StoreInventoryRepository storeInventoryRepository = mock(StoreInventoryRepository.class);
        PriceHistoryRepository priceHistoryRepository = mock(PriceHistoryRepository.class);

        productGeneratorService = new ProductGeneratorService(
            productRepository,
            platformListingRepository,
            offlineStoreRepository,
            storeInventoryRepository,
            priceHistoryRepository
        );
    }

    @Test
    @DisplayName("Clothing products should not keep the default mobile phone image")
    void clothingProductsShouldReplaceKnownMobileImage() {
        String mobileImage = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=80";

        String result = productGeneratorService.selectProductImage(
            "Clothing",
            "Casual Wear",
            "Allen Solly Street Casual Wear 515",
            mobileImage
        );

        assertTrue(result.contains("photo-1515886657613-9f3515b0c78f") || result.contains("photo-1496747611176-843222e1e57c"));
    }

    @Test
    @DisplayName("Mobile phone products should keep a valid phone image")
    void mobileProductsShouldKeepPhoneImage() {
        String mobileImage = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=80";

        String result = productGeneratorService.selectProductImage(
            "Mobile phones",
            "Android",
            "Samsung Galaxy Prime",
            mobileImage
        );

        assertEquals(mobileImage, result);
    }

    @Test
    @DisplayName("Footwear products should use a shoe image fallback")
    void footwearProductsShouldUseFootwearImage() {
        String result = productGeneratorService.selectProductImage(
            "Footwear",
            "Sneakers",
            "Nike Sprint Sneakers 200",
            ""
        );

        assertTrue(result.contains("photo-1542291026-7eec264c27ff"));
    }

    @Test
    @DisplayName("Laptops should use a laptop image fallback")
    void laptopsShouldUseLaptopImage() {
        String result = productGeneratorService.selectProductImage(
            "Laptops",
            "Gaming Laptop",
            "Dell Elite Gaming Laptop 300",
            null
        );

        assertTrue(result.contains("photo-1496181133206-80ce9b88a853"));
    }
}
