package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.ProductCardDto;
import com.pricecomparison.app.dto.ProductDetailsDto;
import com.pricecomparison.app.service.ProductService;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Page<ProductCardDto> getProducts(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(defaultValue = "priceAsc") String sortBy
    ) {
        return productService.findProducts(query, category, brand, minPrice, maxPrice, page, size, sortBy);
    }

    @GetMapping("/search")
    public Page<ProductCardDto> searchProducts(
        @RequestParam String query,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size
    ) {
        return productService.findProducts(query, null, null, null, null, page, size, "priceAsc");
    }

    @GetMapping("/filter")
    public Page<ProductCardDto> filterProducts(
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size
    ) {
        return productService.findProducts(null, category, brand, minPrice, maxPrice, page, size, "priceAsc");
    }

    @GetMapping("/sort")
    public Page<ProductCardDto> sortProducts(
        @RequestParam(defaultValue = "priceAsc") String sortBy,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size
    ) {
        return productService.findProducts(null, null, null, null, null, page, size, sortBy);
    }

    @GetMapping("/{productId}")
    public ProductDetailsDto getProduct(
        @PathVariable Long productId,
        @RequestParam(required = false) Double lat,
        @RequestParam(required = false) Double lng,
        Authentication authentication
    ) {
        return productService.getProductDetails(productId, lat, lng, authentication);
    }
}
