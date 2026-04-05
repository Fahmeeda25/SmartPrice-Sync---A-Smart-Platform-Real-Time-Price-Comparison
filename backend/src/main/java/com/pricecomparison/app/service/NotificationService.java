package com.pricecomparison.app.service;

import com.pricecomparison.app.config.AppProperties;
import com.pricecomparison.app.dto.ProductAlertDto;
import com.pricecomparison.app.dto.ProductAlertRequest;
import com.pricecomparison.app.dto.UserNotificationDto;
import com.pricecomparison.app.entity.PlatformListing;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.entity.ProductAlert;
import com.pricecomparison.app.entity.StoreInventory;
import com.pricecomparison.app.entity.User;
import com.pricecomparison.app.entity.UserNotification;
import com.pricecomparison.app.repository.PlatformListingRepository;
import com.pricecomparison.app.repository.PriceHistoryRepository;
import com.pricecomparison.app.repository.ProductAlertRepository;
import com.pricecomparison.app.repository.ProductRepository;
import com.pricecomparison.app.repository.StoreInventoryRepository;
import com.pricecomparison.app.repository.UserNotificationRepository;
import com.pricecomparison.app.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final AppProperties appProperties;
    private final ProductAlertRepository productAlertRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final PlatformListingRepository platformListingRepository;
    private final StoreInventoryRepository storeInventoryRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    public NotificationService(
        AppProperties appProperties,
        ProductAlertRepository productAlertRepository,
        ProductRepository productRepository,
        UserRepository userRepository,
        UserNotificationRepository userNotificationRepository,
        PlatformListingRepository platformListingRepository,
        StoreInventoryRepository storeInventoryRepository,
        PriceHistoryRepository priceHistoryRepository
    ) {
        this.appProperties = appProperties;
        this.productAlertRepository = productAlertRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.userNotificationRepository = userNotificationRepository;
        this.platformListingRepository = platformListingRepository;
        this.storeInventoryRepository = storeInventoryRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    public ProductAlertDto subscribe(Authentication authentication, ProductAlertRequest request) {
        User user = getUser(authentication);
        Product product = productRepository.findById(request.productId())
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        ProductAlert alert = productAlertRepository.findByUserIdAndProductId(user.getId(), product.getId()).orElseGet(ProductAlert::new);
        alert.setUser(user);
        alert.setProduct(product);
        alert.setActive(true);
        alert.setUpdatedAt(LocalDateTime.now());
        productAlertRepository.save(alert);
        return toAlertDto(alert);
    }

    public void unsubscribe(Authentication authentication, Long productId) {
        User user = getUser(authentication);
        ProductAlert alert = productAlertRepository.findByUserIdAndProductId(user.getId(), productId)
            .orElseThrow(() -> new IllegalArgumentException("Alert not found"));
        alert.setActive(false);
        alert.setUpdatedAt(LocalDateTime.now());
        productAlertRepository.save(alert);
    }

    public boolean isSubscribed(Authentication authentication, Long productId) {
        if (authentication == null) {
            return false;
        }
        return userRepository.findByEmail(authentication.getName())
            .flatMap(user -> productAlertRepository.findByUserIdAndProductId(user.getId(), productId))
            .map(ProductAlert::isActive)
            .orElse(false);
    }

    public List<ProductAlertDto> getAlerts(Authentication authentication) {
        User user = getUser(authentication);
        return productAlertRepository.findByUserIdAndActiveTrue(user.getId()).stream()
            .map(this::toAlertDto)
            .toList();
    }

    public List<UserNotificationDto> getNotifications(Authentication authentication) {
        User user = getUser(authentication);
        return userNotificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
            .map(notification -> new UserNotificationDto(
                notification.getId(),
                notification.getProduct().getId(),
                notification.getProduct().getName(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
            ))
            .toList();
    }

    public void markRead(Authentication authentication, Long notificationId) {
        User user = getUser(authentication);
        UserNotification notification = userNotificationRepository.findById(notificationId)
            .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Notification does not belong to user");
        }
        notification.setRead(true);
        userNotificationRepository.save(notification);
    }

    @Scheduled(fixedDelayString = "${app.notifications.check-interval-ms:3600000}")
    public void runLowestPriceNotifications() {
        if (!appProperties.getNotifications().isEnabled()) {
            return;
        }
        for (ProductAlert alert : productAlertRepository.findByActiveTrue()) {
            BigDecimal currentBestPrice = currentBestPrice(alert.getProduct().getId());
            if (currentBestPrice == null) {
                continue;
            }
            BigDecimal historicalLowest = priceHistoryRepository.findLowestRecordedPrice(alert.getProduct().getId());
            if (historicalLowest == null) {
                continue;
            }
            boolean atLowest = currentBestPrice.compareTo(historicalLowest) <= 0;
            boolean alreadyTriggeredForSamePrice = alert.getLastTriggeredPrice() != null
                && alert.getLastTriggeredPrice().compareTo(currentBestPrice) == 0
                && alert.isNotified();
            if (atLowest && !alreadyTriggeredForSamePrice) {
                UserNotification notification = new UserNotification();
                notification.setUser(alert.getUser());
                notification.setProduct(alert.getProduct());
                notification.setMessage("Your viewed product \"" + alert.getProduct().getName() + "\" is now at its cheapest tracked price: INR " + currentBestPrice + ". SmartPrice Sync suggests buying it today.");
                userNotificationRepository.save(notification);
                alert.setNotified(true);
                alert.setLastTriggeredPrice(currentBestPrice);
                alert.setUpdatedAt(LocalDateTime.now());
                productAlertRepository.save(alert);
            }
        }
    }

    private ProductAlertDto toAlertDto(ProductAlert alert) {
        return new ProductAlertDto(
            alert.getId(),
            alert.getProduct().getId(),
            alert.getProduct().getName(),
            currentBestPrice(alert.getProduct().getId()),
            alert.isActive(),
            alert.isNotified(),
            alert.getLastTriggeredPrice(),
            alert.getCreatedAt()
        );
    }

    private BigDecimal currentBestPrice(Long productId) {
        List<BigDecimal> online = platformListingRepository.findByProductId(productId).stream()
            .filter(PlatformListing::isInStock)
            .map(item -> item.getPrice().add(item.getShippingCost()))
            .toList();
        List<BigDecimal> offline = storeInventoryRepository.findByProductId(productId).stream()
            .filter(StoreInventory::isAvailable)
            .map(StoreInventory::getPrice)
            .toList();
        return java.util.stream.Stream.concat(online.stream(), offline.stream())
            .min(Comparator.naturalOrder())
            .orElse(null);
    }

    private User getUser(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Login required");
        }
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}

