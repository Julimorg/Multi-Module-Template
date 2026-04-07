package com.ecommerce.order.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    @Data
    public static class PlaceOrderRequest {
        @NotBlank
        private String receiverName;
        @NotBlank
        private String receiverPhone;
        @NotBlank
        private String shippingAddress;
        private String note;
        @NotNull
        private String paymentMethod;
    }

    @Data
    public static class CartItemRequest {
        @NotNull
        private Long productId;
        @Min(1)
        private Integer quantity;
    }

    @Data
    public static class OrderResponse {
        private Long id;
        private String orderCode;
        private List<OrderItemResponse> items;
        private BigDecimal subtotal;
        private BigDecimal shippingFee;
        private BigDecimal discount;
        private BigDecimal total;
        private String receiverName;
        private String receiverPhone;
        private String shippingAddress;
        private String note;
        private String status;
        private String paymentMethod;
        private LocalDateTime createdAt;
    }

    @Data
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data
    public static class CartResponse {
        private Long id;
        private List<CartItemResponse> items;
        private BigDecimal total;
        private Integer totalItems;
    }

    @Data
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
