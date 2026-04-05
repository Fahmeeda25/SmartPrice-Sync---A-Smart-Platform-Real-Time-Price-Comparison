package com.pricecomparison.app.dto;

import java.util.List;

public record AuthResponse(
    String token,
    String email,
    String fullName,
    String role,
    List<String> roles
) {
}
