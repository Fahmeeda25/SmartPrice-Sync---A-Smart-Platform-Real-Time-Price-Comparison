package com.pricecomparison.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductAlertDto(
    Long id,
    Long productId,
    String productName,
    BigDecimal currentBestPrice,
    boolean active,
    boolean notified,
    BigDecimal lastTriggeredPrice,
    LocalDateTime createdAt
) {
}
