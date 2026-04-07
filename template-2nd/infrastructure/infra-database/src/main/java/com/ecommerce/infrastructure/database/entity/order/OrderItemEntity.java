package com.ecommerce.infrastructure.database.entity.order;

import com.ecommerce.infrastructure.database.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @Column(nullable = false)
    private String productId;

    @Column(nullable = false)
    private String productName;         // Snapshot tên SP lúc đặt hàng

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;       // Snapshot giá lúc đặt hàng

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;        // unitPrice * quantity
}
