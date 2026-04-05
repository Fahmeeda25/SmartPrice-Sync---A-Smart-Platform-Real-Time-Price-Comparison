package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.ListingDto;
import com.pricecomparison.app.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
    private final ProductService productService;

    public ListingController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{productId}")
    public List<ListingDto> getListings(@PathVariable Long productId) {
        return productService.getListings(productId);
    }
}
