package com.pricecomparison.app.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailsDto(
    Long id,
    String sku,
    String name,
    String description,
    String category,
    String subCategory,
    String brand,
    String imageUrl,
    BigDecimal basePrice,
    BigDecimal rating,
    Integer reviewCount,
    List<ListingDto> listings,
    List<StoreAvailabilityDto> nearbyStores,
    BigDecimal bestPrice,
    String bestDealSource,
    String bestDealLabel,
    boolean alertSubscribed
) {
}
