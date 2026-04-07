package com.ecommerce.payment.controller;

import com.ecommerce.payment.dto.PaymentDtos.*;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ApiResponse<PaymentResponse> initiate(@Valid @RequestBody PaymentRequest request) {
        return ApiResponse.success(paymentService.initiate(request));
    }

    @GetMapping("/order/{orderId}")
    public ApiResponse<PaymentResponse> getByOrder(@PathVariable Long orderId) {
        return ApiResponse.success(paymentService.getByOrderId(orderId));
    }

    /** VNPay redirect callback — không cần auth */
    @GetMapping("/vnpay/callback")
    public ApiResponse<PaymentResponse> vnpayCallback(VnpayCallbackRequest callback) {
        return ApiResponse.success(paymentService.handleVnpayCallback(callback));
    }

    @PostMapping("/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PaymentResponse> refund(@Valid @RequestBody RefundRequest request) {
        return ApiResponse.success(paymentService.refund(request));
    }
}
