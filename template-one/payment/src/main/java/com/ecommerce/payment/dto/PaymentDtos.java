package com.ecommerce.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDtos {

    @Data
    public static class PaymentRequest {
        @NotNull
        private Long orderId;
        @NotNull
        private String method;
        private String returnUrl;   // For redirect-based gateways (VNPay, Momo)
    }

    @Data
    public static class PaymentResponse {
        private Long id;
        private Long orderId;
        private BigDecimal amount;
        private String method;
        private String status;
        private String transactionId;
        private LocalDateTime paidAt;
        private String paymentUrl;  // Redirect URL (VNPay, Momo)
    }

    @Data
    public static class VnpayCallbackRequest {
        private String vnp_TxnRef;
        private String vnp_ResponseCode;
        private String vnp_TransactionNo;
        private String vnp_Amount;
        private String vnp_SecureHash;
    }

    @Data
    public static class RefundRequest {
        @NotNull
        private Long paymentId;
        private String reason;
    }
}
