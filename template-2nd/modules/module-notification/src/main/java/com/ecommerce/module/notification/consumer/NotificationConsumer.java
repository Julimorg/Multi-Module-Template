package com.ecommerce.module.notification.consumer;

import com.ecommerce.common.dto.event.OrderCreatedEvent;
import com.ecommerce.common.dto.event.OrderStatusChangedEvent;
import com.ecommerce.common.dto.event.UserRegisteredEvent;
import com.ecommerce.infrastructure.kafka.config.KafkaTopics;
import com.ecommerce.module.notification.service.EmailService;
import com.ecommerce.module.notification.service.RealtimeNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final EmailService              emailService;
    private final RealtimeNotificationService realtimeService;

    // ─── Đơn hàng được tạo → gửi email xác nhận ─────
    @KafkaListener(
        topics   = KafkaTopics.ORDER_CREATED,
        groupId  = "notification-group"
    )
    public void onOrderCreated(
            @Payload OrderCreatedEvent event,
            @Header(KafkaHeaders.RECEIVED_KEY) String key) {

        log.info("Consumed ORDER_CREATED: orderId={}", event.getOrderId());

        try {
            // Gửi email xác nhận đơn hàng
            emailService.sendOrderConfirmation(
                    event.getUserEmail(),
                    event.getOrderCode(),
                    event.getTotalAmount()
            );

            // Gửi realtime notification qua SocketIO
            realtimeService.sendToUser(event.getUserId(),
                    "ORDER_CREATED",
                    "Đơn hàng " + event.getOrderCode() + " đã được đặt thành công!"
            );

        } catch (Exception e) {
            log.error("Failed to send notification for order: {}", event.getOrderId(), e);
            // Không throw để tránh Kafka retry loop
        }
    }

    // ─── Trạng thái đơn thay đổi → thông báo user ───
    @KafkaListener(
        topics  = KafkaTopics.ORDER_STATUS_CHANGED,
        groupId = "notification-group"
    )
    public void onOrderStatusChanged(@Payload OrderStatusChangedEvent event) {

        log.info("Consumed ORDER_STATUS_CHANGED: orderId={}, {} -> {}",
                event.getOrderId(), event.getOldStatus(), event.getNewStatus());

        try {
            String message = buildStatusMessage(event.getOrderCode(), event.getNewStatus());

            emailService.sendOrderStatusUpdate(
                    event.getUserEmail(),
                    event.getOrderCode(),
                    event.getNewStatus(),
                    message
            );

            realtimeService.sendToUser(event.getUserId(), "ORDER_STATUS_CHANGED", message);

        } catch (Exception e) {
            log.error("Failed to send status notification for order: {}", event.getOrderId(), e);
        }
    }

    // ─── User đăng ký → gửi email chào mừng ─────────
    @KafkaListener(
        topics  = KafkaTopics.USER_REGISTERED,
        groupId = "notification-group"
    )
    public void onUserRegistered(@Payload UserRegisteredEvent event) {

        log.info("Consumed USER_REGISTERED: userId={}", event.getUserId());

        try {
            emailService.sendWelcomeEmail(event.getEmail(), event.getFullName());
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", event.getEmail(), e);
        }
    }

    // ─── Private helpers ─────────────────────────────

    private String buildStatusMessage(String orderCode, String status) {
        return switch (status) {
            case "CONFIRMED" -> "Đơn hàng " + orderCode + " đã được xác nhận.";
            case "SHIPPING"  -> "Đơn hàng " + orderCode + " đang được giao đến bạn.";
            case "DELIVERED" -> "Đơn hàng " + orderCode + " đã giao thành công!";
            case "CANCELLED" -> "Đơn hàng " + orderCode + " đã bị huỷ.";
            default          -> "Đơn hàng " + orderCode + " có cập nhật mới.";
        };
    }
}
