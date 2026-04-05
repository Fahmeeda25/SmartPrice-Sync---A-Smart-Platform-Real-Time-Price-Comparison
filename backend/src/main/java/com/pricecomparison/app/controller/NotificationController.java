package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.UserNotificationDto;
import com.pricecomparison.app.service.NotificationService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<UserNotificationDto> getNotifications(Authentication authentication) {
        return notificationService.getNotifications(authentication);
    }

    @PutMapping("/{notificationId}/read")
    public void markRead(Authentication authentication, @PathVariable Long notificationId) {
        notificationService.markRead(authentication, notificationId);
    }
}
