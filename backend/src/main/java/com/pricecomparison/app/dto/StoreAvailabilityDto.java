package com.pricecomparison.app.dto;

import java.math.BigDecimal;

public record StoreAvailabilityDto(
    Long storeId,
    String storeName,
    String category,
    String address,
    String phoneNumber,
    Double latitude,
    Double longitude,
    double distanceKm,
    Integer estimatedTravelMinutes,
    BigDecimal price,
    Integer stock,
    boolean available,
    String directionsUrl
) {
}
