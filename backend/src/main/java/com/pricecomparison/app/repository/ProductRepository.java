package com.pricecomparison.app.repository;

import com.pricecomparison.app.entity.Product;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    @Query("""
        select p from Product p
        where (:query is null or lower(p.name) like lower(concat('%', :query, '%'))
            or lower(p.brand) like lower(concat('%', :query, '%'))
            or lower(p.description) like lower(concat('%', :query, '%')))
        and (:category is null or lower(p.category) = lower(:category))
        and (:brand is null or lower(p.brand) = lower(:brand))
        and (:minPrice is null or p.basePrice >= :minPrice)
        and (:maxPrice is null or p.basePrice <= :maxPrice)
        """)
    Page<Product> search(
        @Param("query") String query,
        @Param("category") String category,
        @Param("brand") String brand,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        Pageable pageable
    );
}
