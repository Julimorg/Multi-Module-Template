package com.ecommerce.common.dto.request.product;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

// ─── Create Product ───────────────────────────────────
@Data
public class CreateProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 255)
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    private String sku;
    private String categoryId;
}

// ─── Update Product ───────────────────────────────────
@Data
class UpdateProductRequest {

    @Size(max = 255)
    private String name;

    private String description;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @Min(0)
    private Integer stock;

    private String sku;
    private String categoryId;
    private Boolean active;
}

// ─── Search Products ──────────────────────────────────
@Data
class SearchProductRequest {
    private String keyword;
    private String categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    @Min(0)
    private int page = 0;

    @Max(100)
    private int size = 20;

    private String sortBy   = "createdAt";
    private String sortDir  = "desc";
}
