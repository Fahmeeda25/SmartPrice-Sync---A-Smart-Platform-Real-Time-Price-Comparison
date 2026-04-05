package com.pricecomparison.app.controller;

import com.pricecomparison.app.dto.StoreAvailabilityDto;
import com.pricecomparison.app.service.StoreService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stores")
public class StoreController {
    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/nearby")
    public List<StoreAvailabilityDto> nearbyStores(
        @RequestParam double lat,
        @RequestParam double lng,
        @RequestParam Long productId
    ) {
        return storeService.findNearbyStores(lat, lng, productId);
    }
}
