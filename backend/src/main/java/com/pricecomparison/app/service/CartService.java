package com.pricecomparison.app.service;

import com.pricecomparison.app.dto.CartItemDto;
import com.pricecomparison.app.dto.CartItemRequest;
import com.pricecomparison.app.dto.CartResponse;
import com.pricecomparison.app.entity.CartItem;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.entity.User;
import com.pricecomparison.app.repository.CartItemRepository;
import com.pricecomparison.app.repository.ProductRepository;
import com.pricecomparison.app.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public CartResponse getCart(Authentication authentication) {
        User user = getUser(authentication);
        List<CartItemDto> items = cartItemRepository.findByUserId(user.getId()).stream().map(this::toDto).toList();
        BigDecimal total = items.stream().map(CartItemDto::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, total);
    }

    public CartResponse addToCart(Authentication authentication, CartItemRequest request) {
        User user = getUser(authentication);
        Product product = productRepository.findById(request.productId())
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId()).orElseGet(CartItem::new);
        item.setUser(user);
        item.setProduct(product);
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);
        return getCart(authentication);
    }

    public CartResponse removeItem(Authentication authentication, Long productId) {
        User user = getUser(authentication);
        cartItemRepository.deleteByUserIdAndProductId(user.getId(), productId);
        return getCart(authentication);
    }

    private CartItemDto toDto(CartItem item) {
        BigDecimal unitPrice = item.getProduct().getBasePrice();
        return new CartItemDto(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getImageUrl(),
            item.getQuantity(),
            unitPrice,
            unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
        );
    }

    private User getUser(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Login required");
        }
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
