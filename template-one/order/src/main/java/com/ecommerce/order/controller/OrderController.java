package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderDtos.*;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> placeOrder(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody PlaceOrderRequest request) {
        return ApiResponse.created(orderService.placeOrder(userId, request));
    }

    @GetMapping
    public ApiResponse<Page<OrderResponse>> myOrders(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(orderService.getMyOrders(userId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> getOrder(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        return ApiResponse.success(orderService.getMyOrder(userId, id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderResponse> cancel(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        return ApiResponse.success(orderService.cancelOrder(userId, id));
    }

    // Admin only
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ApiResponse.success(orderService.updateStatus(id, status));
    }
}
