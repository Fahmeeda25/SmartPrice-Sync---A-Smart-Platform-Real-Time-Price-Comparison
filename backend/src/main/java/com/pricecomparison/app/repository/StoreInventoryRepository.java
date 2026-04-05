package com.pricecomparison.app.repository;

import com.pricecomparison.app.entity.StoreInventory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreInventoryRepository extends JpaRepository<StoreInventory, Long> {
    List<StoreInventory> findByProductId(Long productId);
}
