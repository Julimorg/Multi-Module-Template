package com.ecommerce.infrastructure.database.repository.product;

import com.ecommerce.infrastructure.database.entity.product.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {

    Page<ProductEntity> findByActiveTrue(Pageable pageable);

    Page<ProductEntity> findByCategoryIdAndActiveTrue(String categoryId, Pageable pageable);

    @Query("""
            SELECT p FROM ProductEntity p
            WHERE p.active = true
            AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:categoryId IS NULL OR p.category.id = :categoryId)
            AND (:minPrice IS NULL OR p.price >= :minPrice)
            AND (:maxPrice IS NULL OR p.price <= :maxPrice)
            """)
    Page<ProductEntity> searchProducts(
            @Param("keyword")    String keyword,
            @Param("categoryId") String categoryId,
            @Param("minPrice")   BigDecimal minPrice,
            @Param("maxPrice")   BigDecimal maxPrice,
            Pageable pageable
    );

    boolean existsBySkuAndIdNot(String sku, String id);
}
