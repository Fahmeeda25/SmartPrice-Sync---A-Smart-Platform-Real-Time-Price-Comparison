package com.pricecomparison.app.dto;

import java.math.BigDecimal;

public record ListingDto(
    Long id,
    String platformName,
    BigDecimal price,
    BigDecimal shippingCost,
    boolean inStock,
    String productUrl
) {
}
