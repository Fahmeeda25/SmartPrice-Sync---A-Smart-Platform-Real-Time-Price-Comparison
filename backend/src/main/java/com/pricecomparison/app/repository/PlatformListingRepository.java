package com.pricecomparison.app.repository;

import com.pricecomparison.app.entity.PlatformListing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlatformListingRepository extends JpaRepository<PlatformListing, Long> {
    List<PlatformListing> findByProductId(Long productId);
    Optional<PlatformListing> findByProductIdAndPlatformName(Long productId, String platformName);
}
