package com.pricecomparison.app.dto;

import java.math.BigDecimal;

public record ProductCardDto(
    Long id,
    String sku,
    String name,
    String category,
    String subCategory,
    String brand,
    String imageUrl,
    BigDecimal basePrice,
    BigDecimal rating,
    Integer reviewCount,
    BigDecimal bestPrice,
    String bestSource,
    boolean availableOffline
) {
}
