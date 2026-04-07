package com.ecommerce.product.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

public class ProductDtos {

    @Data
    public static class ProductRequest {
        @NotBlank(message = "Tên sản phẩm không được để trống")
        private String name;

        private String description;

        @NotNull(message = "Giá không được để trống")
        @DecimalMin(value = "0.0", inclusive = false)
        private BigDecimal price;

        private BigDecimal salePrice;

        @Min(value = 0, message = "Số lượng tồn kho không được âm")
        private Integer stock = 0;

        private String sku;
        private String imageUrl;
        private List<String> images;
        private Long categoryId;
    }

    @Data
    public static class ProductResponse {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private BigDecimal price;
        private BigDecimal salePrice;
        private BigDecimal effectivePrice;
        private Integer stock;
        private String sku;
        private String imageUrl;
        private List<String> images;
        private CategoryResponse category;
        private String status;
    }

    @Data
    public static class CategoryRequest {
        @NotBlank
        private String name;
        private String description;
        private String imageUrl;
        private Long parentId;
    }

    @Data
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private String imageUrl;
    }

    @Data
    public static class ProductSearchRequest {
        private String keyword;
        private Long categoryId;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private String status;
        private int page = 0;
        private int size = 20;
        private String sortBy = "createdAt";
        private String sortDir = "desc";
    }
}
