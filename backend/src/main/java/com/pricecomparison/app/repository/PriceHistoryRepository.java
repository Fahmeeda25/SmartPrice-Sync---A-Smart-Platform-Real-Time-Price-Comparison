package com.pricecomparison.app.repository;

import com.pricecomparison.app.entity.PriceHistory;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    @Query("select min(p.price) from PriceHistory p where p.product.id = :productId")
    BigDecimal findLowestRecordedPrice(@Param("productId") Long productId);
}
