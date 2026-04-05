package com.pricecomparison.app.service;

import com.pricecomparison.app.dto.StoreAvailabilityDto;
import com.pricecomparison.app.entity.StoreInventory;
import com.pricecomparison.app.repository.StoreInventoryRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StoreService {
    private final StoreInventoryRepository storeInventoryRepository;

    public StoreService(StoreInventoryRepository storeInventoryRepository) {
        this.storeInventoryRepository = storeInventoryRepository;
    }

    public List<StoreAvailabilityDto> findNearbyStores(double lat, double lng, Long productId) {
        return storeInventoryRepository.findByProductId(productId).stream()
            .map(item -> toStoreAvailabilityDto(item, lat, lng))
            .sorted(Comparator.comparing(StoreAvailabilityDto::distanceKm).thenComparing(StoreAvailabilityDto::price))
            .toList();
    }

    public StoreAvailabilityDto toStoreAvailabilityDto(StoreInventory inventory) {
        return toStoreAvailabilityDto(inventory, inventory.getStore().getLatitude(), inventory.getStore().getLongitude());
    }

    public StoreAvailabilityDto toStoreAvailabilityDto(StoreInventory inventory, double lat, double lng) {
        double distance = haversineKm(lat, lng, inventory.getStore().getLatitude(), inventory.getStore().getLongitude());
        int travelMinutes = (int) Math.max(4, Math.round((distance / 22.0) * 60));
        String directionsUrl = "https://www.google.com/maps/dir/" + lat + "," + lng + "/" + inventory.getStore().getLatitude() + "," + inventory.getStore().getLongitude();
        return new StoreAvailabilityDto(
            inventory.getStore().getId(),
            inventory.getStore().getName(),
            inventory.getStore().getCategory(),
            inventory.getStore().getAddress(),
            inventory.getStore().getPhoneNumber(),
            inventory.getStore().getLatitude(),
            inventory.getStore().getLongitude(),
            Math.round(distance * 100.0) / 100.0,
            travelMinutes,
            inventory.getPrice(),
            inventory.getStock(),
            inventory.isAvailable(),
            directionsUrl
        );
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * earthRadius * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
