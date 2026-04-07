package com.ecommerce.payment.entity;

import com.ecommerce.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment extends BaseEntity {

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Method method;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.PENDING;

    private String transactionId;    // ID từ cổng thanh toán
    private String gatewayResponse;  // Raw response JSON
    private LocalDateTime paidAt;

    public enum Method {
        COD, BANK_TRANSFER, VNPAY, MOMO, CREDIT_CARD
    }

    public enum Status {
        PENDING, COMPLETED, FAILED, REFUNDED
    }
}
