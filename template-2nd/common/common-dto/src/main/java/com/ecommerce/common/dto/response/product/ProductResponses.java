package com.ecommerce.common.dto.response.product;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// ─── Product Summary (dùng trong list) ───────────────
@Data
@Builder
public class ProductResponse {
    private String id;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private String categoryName;
    private LocalDateTime createdAt;
}

// ─── Product Detail (dùng trong chi tiết) ────────────
@Data
@Builder
class ProductDetailResponse {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private String sku;
    private Boolean active;
    private String categoryId;
    private String categoryName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

// ─── Category ─────────────────────────────────────────
@Data
@Builder
class CategoryResponse {
    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private int productCount;
}
