package com.pricecomparison.app.repository;

import com.pricecomparison.app.entity.ProductAlert;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductAlertRepository extends JpaRepository<ProductAlert, Long> {
    Optional<ProductAlert> findByUserIdAndProductId(Long userId, Long productId);
    List<ProductAlert> findByUserIdAndActiveTrue(Long userId);
    List<ProductAlert> findByActiveTrue();
}
