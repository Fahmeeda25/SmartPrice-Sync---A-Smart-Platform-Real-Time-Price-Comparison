package com.pricecomparison.app.dto;

import jakarta.validation.constraints.NotNull;

public record ProductAlertRequest(@NotNull Long productId) {
}
