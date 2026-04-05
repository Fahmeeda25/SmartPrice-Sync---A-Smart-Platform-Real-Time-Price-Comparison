package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.CartItemRequest;
import com.pricecomparison.app.dto.CartResponse;
import com.pricecomparison.app.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(Authentication authentication) {
        return cartService.getCart(authentication);
    }

    @PostMapping
    public CartResponse addToCart(Authentication authentication, @Valid @RequestBody CartItemRequest request) {
        return cartService.addToCart(authentication, request);
    }

    @DeleteMapping("/{productId}")
    public CartResponse removeFromCart(Authentication authentication, @PathVariable Long productId) {
        return cartService.removeItem(authentication, productId);
    }
}
