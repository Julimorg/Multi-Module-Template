package com.ecommerce.common.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// ─── Order Events ─────────────────────────────────────

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class OrderCreatedEvent {
    private String orderId;
    private String userId;
    private String userEmail;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class OrderStatusChangedEvent {
    private String orderId;
    private String userId;
    private String userEmail;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime changedAt;
}

// ─── User Events ──────────────────────────────────────

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class UserRegisteredEvent {
    private String userId;
    private String email;
    private String fullName;
    private LocalDateTime registeredAt;
}

// ─── Product Events ───────────────────────────────────

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class ProductOutOfStockEvent {
    private String productId;
    private String productName;
    private LocalDateTime occurredAt;
}
