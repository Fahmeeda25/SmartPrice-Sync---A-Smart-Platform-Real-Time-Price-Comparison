package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.ProductAlertDto;
import com.pricecomparison.app.dto.ProductAlertRequest;
import com.pricecomparison.app.service.NotificationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final NotificationService notificationService;

    public AlertController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<ProductAlertDto> getAlerts(Authentication authentication) {
        return notificationService.getAlerts(authentication);
    }

    @PostMapping
    public ProductAlertDto subscribe(Authentication authentication, @Valid @RequestBody ProductAlertRequest request) {
        return notificationService.subscribe(authentication, request);
    }

    @DeleteMapping("/{productId}")
    public void unsubscribe(Authentication authentication, @PathVariable Long productId) {
        notificationService.unsubscribe(authentication, productId);
    }
}
