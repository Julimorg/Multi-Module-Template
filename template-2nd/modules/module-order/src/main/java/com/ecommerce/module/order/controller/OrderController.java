package com.ecommerce.module.order.controller;

import com.ecommerce.common.dto.request.order.CreateOrderRequest;
import com.ecommerce.common.dto.response.ApiResponse;
import com.ecommerce.common.dto.response.PageResponse;
import com.ecommerce.common.dto.response.order.OrderResponse;
import com.ecommerce.common.dto.response.order.OrderStatisticsResponse;
import com.ecommerce.infrastructure.database.entity.order.OrderEntity.OrderStatus;
import com.ecommerce.module.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/v1/orders
     * Tạo đơn hàng — user đã đăng nhập
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateOrderRequest request) {

        OrderResponse order = orderService.createOrder(
                userDetails.getUsername(),   // userId
                userDetails.getUsername(),   // email (custom theo UserDetails của bạn)
                request
        );
        return ResponseEntity.status(201).body(ApiResponse.created(order));
    }

    /**
     * GET /api/v1/orders/my?page=0&size=10
     * Lấy đơn hàng của user hiện tại
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getOrdersByUser(userDetails.getUsername(), page, size)
        ));
    }

    /**
     * GET /api/v1/orders/{id}
     * Lấy chi tiết đơn hàng
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getOrderById(id, userDetails.getUsername())
        ));
    }

    /**
     * POST /api/v1/orders/{id}/cancel
     * Huỷ đơn hàng
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.cancelOrder(id, userDetails.getUsername())
        ));
    }

    /**
     * PATCH /api/v1/orders/{id}/status
     * Cập nhật trạng thái — chỉ ADMIN
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable String id,
            @RequestParam OrderStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.updateOrderStatus(id, status, userDetails.getUsername())
        ));
    }

    /**
     * GET /api/v1/orders/statistics?year=2024
     * Thống kê chi tiêu của user
     */
    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderStatisticsResponse>> getStatistics(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "2024") int year) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getSpendingStatistics(userDetails.getUsername(), year)
        ));
    }
}
