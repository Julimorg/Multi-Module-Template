package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentDtos.*;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Khởi tạo payment cho một order.
     * - COD / BANK_TRANSFER: tạo payment PENDING, không cần redirect.
     * - VNPAY / MOMO: trả về paymentUrl để redirect.
     */
    @Transactional
    public PaymentResponse initiate(PaymentRequest request) {
        if (paymentRepository.existsByOrderIdAndStatus(request.getOrderId(), Payment.Status.COMPLETED)) {
            throw AppException.conflict("Đơn hàng này đã được thanh toán");
        }

        Payment.Method method = Payment.Method.valueOf(request.getMethod().toUpperCase());

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .method(method)
                .build();

        Payment saved = paymentRepository.save(payment);
        PaymentResponse response = toResponse(saved);

        // Redirect-based gateways: build payment URL
        if (method == Payment.Method.VNPAY) {
            response.setPaymentUrl(buildVnpayUrl(saved, request.getReturnUrl()));
        } else if (method == Payment.Method.MOMO) {
            response.setPaymentUrl(buildMomoUrl(saved, request.getReturnUrl()));
        }

        return response;
    }

    /**
     * Callback từ VNPay sau khi user hoàn tất thanh toán.
     */
    @Transactional
    public PaymentResponse handleVnpayCallback(VnpayCallbackRequest callback) {
        Payment payment = paymentRepository.findByOrderId(
                Long.parseLong(callback.getVnp_TxnRef()))
                .orElseThrow(() -> AppException.notFound("Payment", 0L));

        boolean success = "00".equals(callback.getVnp_ResponseCode());

        payment.setTransactionId(callback.getVnp_TransactionNo());
        payment.setGatewayResponse(callback.toString());
        payment.setStatus(success ? Payment.Status.COMPLETED : Payment.Status.FAILED);

        if (success) {
            payment.setPaidAt(LocalDateTime.now());
            log.info("Payment completed for orderId={}", payment.getOrderId());
        } else {
            log.warn("Payment failed for orderId={}, code={}",
                    payment.getOrderId(), callback.getVnp_ResponseCode());
        }

        return toResponse(paymentRepository.save(payment));
    }

    /**
     * Hoàn tiền — chỉ ADMIN thực hiện.
     */
    @Transactional
    public PaymentResponse refund(RefundRequest request) {
        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> AppException.notFound("Payment", request.getPaymentId()));

        if (payment.getStatus() != Payment.Status.COMPLETED) {
            throw AppException.badRequest("Chỉ có thể hoàn tiền cho thanh toán đã hoàn thành");
        }

        payment.setStatus(Payment.Status.REFUNDED);
        log.info("Refund initiated for paymentId={}, reason={}", payment.getId(), request.getReason());

        return toResponse(paymentRepository.save(payment));
    }

    public PaymentResponse getByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(this::toResponse)
                .orElseThrow(() -> AppException.badRequest("Không tìm thấy payment cho đơn hàng này"));
    }

    // ── placeholder gateway builders ────────────────────────────────────────

    private String buildVnpayUrl(Payment payment, String returnUrl) {
        // TODO: implement VNPay SDK integration
        return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?vnp_TxnRef=" + payment.getOrderId();
    }

    private String buildMomoUrl(Payment payment, String returnUrl) {
        // TODO: implement MoMo SDK integration
        return "https://test-payment.momo.vn/v2/gateway/pay?orderId=" + payment.getOrderId();
    }

    private PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setOrderId(p.getOrderId());
        r.setAmount(p.getAmount());
        r.setMethod(p.getMethod().name());
        r.setStatus(p.getStatus().name());
        r.setTransactionId(p.getTransactionId());
        r.setPaidAt(p.getPaidAt());
        return r;
    }
}
