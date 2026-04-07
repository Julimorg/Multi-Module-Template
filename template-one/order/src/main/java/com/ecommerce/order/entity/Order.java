package com.ecommerce.order.entity;

import com.ecommerce.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String orderCode;

    @Column(nullable = false)
    private Long userId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Builder.Default
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    // Shipping address snapshot
    private String receiverName;
    private String receiverPhone;
    private String shippingAddress;

    private String note;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    public enum Status {
        PENDING,        // Chờ xác nhận
        CONFIRMED,      // Đã xác nhận
        PROCESSING,     // Đang xử lý
        SHIPPING,       // Đang giao
        DELIVERED,      // Đã giao
        CANCELLED,      // Đã huỷ
        REFUNDED        // Đã hoàn tiền
    }

    public enum PaymentMethod {
        COD, BANK_TRANSFER, VNPAY, MOMO, CREDIT_CARD
    }
}
