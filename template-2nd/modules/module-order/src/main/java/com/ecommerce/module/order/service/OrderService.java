package com.ecommerce.module.order.service;

import com.ecommerce.common.dto.event.OrderCreatedEvent;
import com.ecommerce.common.dto.event.OrderStatusChangedEvent;
import com.ecommerce.common.dto.request.order.CreateOrderRequest;
import com.ecommerce.common.dto.response.PageResponse;
import com.ecommerce.common.dto.response.order.OrderResponse;
import com.ecommerce.common.dto.response.order.OrderStatisticsResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.infrastructure.database.entity.order.OrderEntity;
import com.ecommerce.infrastructure.database.entity.order.OrderEntity.OrderStatus;
import com.ecommerce.infrastructure.database.entity.order.OrderItemEntity;
import com.ecommerce.infrastructure.database.entity.product.ProductEntity;
import com.ecommerce.infrastructure.database.repository.order.OrderRepository;
import com.ecommerce.infrastructure.database.repository.product.ProductRepository;
import com.ecommerce.infrastructure.kafka.config.KafkaTopics;
import com.ecommerce.module.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository               orderRepository;
    private final ProductRepository             productRepository;
    private final OrderMapper                   orderMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Đơn giản hoá — production nên dùng sequence từ DB
    private static final AtomicLong orderCounter = new AtomicLong(0);

    // ─── Tạo đơn hàng ────────────────────────────────
    @Transactional
    public OrderResponse createOrder(String userId, String userEmail,
                                     CreateOrderRequest request) {
        List<OrderItemEntity> items    = new ArrayList<>();
        BigDecimal totalAmount         = BigDecimal.ZERO;

        // Validate và trừ tồn kho từng sản phẩm
        for (var itemReq : request.getItems()) {
            ProductEntity product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND,
                            "Product not found: " + itemReq.getProductId()));

            if (product.getStock() < itemReq.getQuantity()) {
                throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK,
                        "Not enough stock for: " + product.getName());
            }

            // Trừ tồn kho
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            items.add(OrderItemEntity.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(itemReq.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }

        BigDecimal shippingFee = calculateShippingFee(totalAmount);

        OrderEntity order = OrderEntity.builder()
                .userId(userId)
                .orderCode(generateOrderCode())
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount.add(shippingFee))
                .shippingFee(shippingFee)
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .items(items)
                .build();

        items.forEach(item -> item.setOrder(order));
        OrderEntity saved = orderRepository.save(order);

        // ─── Publish Kafka event ──────────────────────
        kafkaTemplate.send(KafkaTopics.ORDER_CREATED,
                saved.getId(),
                OrderCreatedEvent.builder()
                        .orderId(saved.getId())
                        .orderCode(saved.getOrderCode())
                        .userId(userId)
                        .userEmail(userEmail)
                        .totalAmount(saved.getTotalAmount())
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        log.info("Order created: orderId={}, userId={}, total={}",
                saved.getId(), userId, saved.getTotalAmount());

        return orderMapper.toResponse(saved);
    }

    // ─── Cập nhật trạng thái đơn hàng ────────────────
    @Transactional
    public OrderResponse updateOrderStatus(String orderId, OrderStatus newStatus,
                                           String userEmail) {
        OrderEntity order = findOrderOrThrow(orderId);
        OrderStatus oldStatus = order.getStatus();

        validateStatusTransition(oldStatus, newStatus);
        order.setStatus(newStatus);
        orderRepository.save(order);

        // ─── Publish Kafka event ──────────────────────
        kafkaTemplate.send(KafkaTopics.ORDER_STATUS_CHANGED,
                orderId,
                OrderStatusChangedEvent.builder()
                        .orderId(orderId)
                        .userId(order.getUserId())
                        .userEmail(userEmail)
                        .oldStatus(oldStatus.name())
                        .newStatus(newStatus.name())
                        .changedAt(LocalDateTime.now())
                        .build()
        );

        log.info("Order status changed: orderId={}, {} -> {}", orderId, oldStatus, newStatus);
        return orderMapper.toResponse(order);
    }

    // ─── Huỷ đơn hàng ────────────────────────────────
    @Transactional
    public OrderResponse cancelOrder(String orderId, String userId) {
        OrderEntity order = findOrderOrThrow(orderId);

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }

        // Hoàn lại tồn kho
        order.getItems().forEach(item -> {
            productRepository.findById(item.getProductId()).ifPresent(product -> {
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            });
        });

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        kafkaTemplate.send(KafkaTopics.ORDER_CANCELLED, orderId,
                OrderStatusChangedEvent.builder()
                        .orderId(orderId)
                        .userId(userId)
                        .oldStatus(OrderStatus.PENDING.name())
                        .newStatus(OrderStatus.CANCELLED.name())
                        .changedAt(LocalDateTime.now())
                        .build()
        );

        return orderMapper.toResponse(order);
    }

    // ─── Lấy đơn hàng của user ───────────────────────
    public PageResponse<OrderResponse> getOrdersByUser(String userId, int page, int size) {
        var pageable = PageRequest.of(page, size);
        var orders   = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.of(orders.map(orderMapper::toResponse));
    }

    // ─── Thống kê chi tiêu ───────────────────────────
    public OrderStatisticsResponse getSpendingStatistics(String userId, int year) {
        List<Object[]> monthly = orderRepository.getMonthlyStatsByUser(userId, year);

        BigDecimal yearTotal = monthly.stream()
                .map(row -> (BigDecimal) row[2])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrderStatisticsResponse.builder()
                .userId(userId)
                .year(year)
                .totalSpending(yearTotal)
                .monthlyData(monthly)
                .build();
    }

    // ─── Private helpers ─────────────────────────────

    private OrderEntity findOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    }

    private String generateOrderCode() {
        String date   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long   seq    = orderCounter.incrementAndGet();
        return String.format("ORD-%s-%06d", date, seq);
    }

    private BigDecimal calculateShippingFee(BigDecimal totalAmount) {
        // Miễn phí ship khi đơn >= 500,000 VNĐ
        return totalAmount.compareTo(new BigDecimal("500000")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("30000");
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case PENDING   -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.SHIPPING  || next == OrderStatus.CANCELLED;
            case SHIPPING  -> next == OrderStatus.DELIVERED;
            case DELIVERED -> next == OrderStatus.REFUNDED;
            default        -> false;
        };

        if (!valid) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED,
                    "Cannot change status from " + current + " to " + next);
        }
    }
}
