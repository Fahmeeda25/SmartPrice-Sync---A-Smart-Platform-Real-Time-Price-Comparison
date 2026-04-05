package com.pricecomparison.app.dto;

import java.time.LocalDateTime;

public record UserNotificationDto(
    Long id,
    Long productId,
    String productName,
    String message,
    boolean read,
    LocalDateTime createdAt
) {
}
