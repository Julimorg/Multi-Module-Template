package com.ecommerce.infrastructure.database.repository.order;

import com.ecommerce.infrastructure.database.entity.order.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, String> {

    Page<OrderEntity> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    Optional<OrderEntity> findByOrderCode(String orderCode);

    List<OrderEntity> findByUserIdAndStatus(String userId, OrderEntity.OrderStatus status);

    // ─── Thống kê chi tiêu của user ──────────────────
    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0)
            FROM OrderEntity o
            WHERE o.userId = :userId
            AND o.status = 'DELIVERED'
            AND o.createdAt BETWEEN :from AND :to
            """)
    BigDecimal sumSpendingByUserAndPeriod(
            @Param("userId") String userId,
            @Param("from")   LocalDateTime from,
            @Param("to")     LocalDateTime to
    );

    // ─── Thống kê đơn hàng theo tháng ────────────────
    @Query("""
            SELECT MONTH(o.createdAt), COUNT(o), SUM(o.totalAmount)
            FROM OrderEntity o
            WHERE o.userId = :userId
            AND YEAR(o.createdAt) = :year
            AND o.status = 'DELIVERED'
            GROUP BY MONTH(o.createdAt)
            ORDER BY MONTH(o.createdAt)
            """)
    List<Object[]> getMonthlyStatsByUser(
            @Param("userId") String userId,
            @Param("year")   int year
    );
}
