package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderDtos.*;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.repository.CartRepository;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.service.ProductService;
import com.ecommerce.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductService productService;
    private final ApplicationEventPublisher eventPublisher;

    private static final AtomicLong COUNTER = new AtomicLong();

    @Transactional
    public OrderResponse placeOrder(Long userId, PlaceOrderRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> AppException.badRequest("Giỏ hàng trống"));

        if (cart.getItems().isEmpty()) {
            throw AppException.badRequest("Giỏ hàng trống");
        }

        // Decrease stock for each item
        cart.getItems().forEach(item ->
                productService.decreaseStock(item.getProductId(), item.getQuantity())
        );

        BigDecimal subtotal = cart.getTotal();
        BigDecimal shippingFee = calculateShippingFee(subtotal);
        BigDecimal total = subtotal.add(shippingFee);

        List<OrderItem> orderItems = cart.getItems().stream().map(ci ->
                OrderItem.builder()
                        .productId(ci.getProductId())
                        .productName(ci.getProductName())
                        .productImageUrl(ci.getProductImageUrl())
                        .unitPrice(ci.getUnitPrice())
                        .quantity(ci.getQuantity())
                        .build()
        ).toList();

        Order order = Order.builder()
                .orderCode(generateOrderCode())
                .userId(userId)
                .subtotal(subtotal)
                .shippingFee(shippingFee)
                .total(total)
                .receiverName(request.getReceiverName())
                .receiverPhone(request.getReceiverPhone())
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .paymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod()))
                .build();

        order.setItems(orderItems);
        orderItems.forEach(i -> i.setOrder(order));

        Order saved = orderRepository.save(order);

        // Clear cart
        cart.getItems().clear();
        cartRepository.save(cart);

        log.info("Order placed: {} for userId={}", saved.getOrderCode(), userId);

        return toResponse(saved);
    }

    public Page<OrderResponse> getMyOrders(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    public OrderResponse getMyOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> AppException.notFound("Order", orderId));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> AppException.notFound("Order", orderId));

        if (!order.getStatus().equals(Order.Status.PENDING)) {
            throw AppException.badRequest("Chỉ có thể huỷ đơn hàng đang ở trạng thái chờ xác nhận");
        }

        order.setStatus(Order.Status.CANCELLED);
        order.getItems().forEach(i ->
                productService.increaseStock(i.getProductId(), i.getQuantity())
        );

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> AppException.notFound("Order", orderId));
        order.setStatus(Order.Status.valueOf(status.toUpperCase()));
        return toResponse(orderRepository.save(order));
    }

    private BigDecimal calculateShippingFee(BigDecimal subtotal) {
        // Free shipping over 500k
        return subtotal.compareTo(new BigDecimal("500000")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("30000");
    }

    private String generateOrderCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "ORD-" + date + "-" + String.format("%04d", COUNTER.incrementAndGet());
    }

    private OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.setId(o.getId());
        r.setOrderCode(o.getOrderCode());
        r.setSubtotal(o.getSubtotal());
        r.setShippingFee(o.getShippingFee());
        r.setDiscount(o.getDiscount());
        r.setTotal(o.getTotal());
        r.setReceiverName(o.getReceiverName());
        r.setReceiverPhone(o.getReceiverPhone());
        r.setShippingAddress(o.getShippingAddress());
        r.setNote(o.getNote());
        r.setStatus(o.getStatus().name());
        r.setPaymentMethod(o.getPaymentMethod().name());
        r.setCreatedAt(o.getCreatedAt());
        if (o.getItems() != null) {
            r.setItems(o.getItems().stream().map(i -> {
                OrderItemResponse ir = new OrderItemResponse();
                ir.setProductId(i.getProductId());
                ir.setProductName(i.getProductName());
                ir.setProductImageUrl(i.getProductImageUrl());
                ir.setUnitPrice(i.getUnitPrice());
                ir.setQuantity(i.getQuantity());
                ir.setSubtotal(i.getSubtotal());
                return ir;
            }).toList());
        }
        return r;
    }
}
