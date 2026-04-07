package com.ecommerce.notification.service;

import com.ecommerce.notification.event.NotificationEvents.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Async
    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        String subject = "[Ecommerce] Đặt hàng thành công - " + event.getOrderCode();
        String body = """
                Xin chào %s,
                
                Đơn hàng %s của bạn đã được đặt thành công.
                Tổng thanh toán: %,.0f VNĐ
                
                Chúng tôi sẽ xác nhận và xử lý đơn hàng của bạn sớm nhất có thể.
                
                Trân trọng,
                Ecommerce Team
                """.formatted(event.getReceiverName(), event.getOrderCode(),
                              event.getTotal().doubleValue());

        send(event.getUserEmail(), subject, body);
    }

    @Async
    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        String statusVi = translateStatus(event.getNewStatus());
        String subject = "[Ecommerce] Cập nhật đơn hàng " + event.getOrderCode();
        String body = """
                Đơn hàng %s của bạn đã được cập nhật trạng thái: %s
                """.formatted(event.getOrderCode(), statusVi);

        send(event.getUserEmail(), subject, body);
    }

    @Async
    @EventListener
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        String subject = "[Ecommerce] Xác nhận thanh toán đơn #" + event.getOrderId();
        String body = """
                Thanh toán của bạn đã được xác nhận thành công.
                Số tiền: %,.0f VNĐ
                """.formatted(event.getAmount().doubleValue());

        send(event.getUserEmail(), subject, body);
    }

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private String translateStatus(String status) {
        return switch (status) {
            case "CONFIRMED"  -> "Đã xác nhận";
            case "PROCESSING" -> "Đang xử lý";
            case "SHIPPING"   -> "Đang giao hàng";
            case "DELIVERED"  -> "Đã giao hàng";
            case "CANCELLED"  -> "Đã huỷ";
            case "REFUNDED"   -> "Đã hoàn tiền";
            default -> status;
        };
    }
}
