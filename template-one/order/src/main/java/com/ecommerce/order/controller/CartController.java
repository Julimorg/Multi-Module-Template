package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderDtos.*;
import com.ecommerce.order.service.CartService;
import com.ecommerce.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponse> getCart(@AuthenticationPrincipal Long userId) {
        return ApiResponse.success(cartService.getCart(userId));
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> addItem(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CartItemRequest request) {
        return ApiResponse.success(cartService.addItem(userId, request));
    }

    @PatchMapping("/items/{itemId}")
    public ApiResponse<CartResponse> updateItem(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        return ApiResponse.success(cartService.updateItem(userId, itemId, quantity));
    }

    @DeleteMapping
    public ApiResponse<Void> clearCart(@AuthenticationPrincipal Long userId) {
        cartService.clearCart(userId);
        return ApiResponse.success("Đã xoá giỏ hàng", null);
    }
}
