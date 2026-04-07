package com.ecommerce.notification.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

public class NotificationEvents {

    @Getter
    public static class OrderPlacedEvent extends ApplicationEvent {
        private final Long orderId;
        private final String orderCode;
        private final String userEmail;
        private final String receiverName;
        private final BigDecimal total;

        public OrderPlacedEvent(Object source, Long orderId, String orderCode,
                                String userEmail, String receiverName, BigDecimal total) {
            super(source);
            this.orderId = orderId;
            this.orderCode = orderCode;
            this.userEmail = userEmail;
            this.receiverName = receiverName;
            this.total = total;
        }
    }

    @Getter
    public static class OrderStatusChangedEvent extends ApplicationEvent {
        private final Long orderId;
        private final String orderCode;
        private final String userEmail;
        private final String newStatus;

        public OrderStatusChangedEvent(Object source, Long orderId, String orderCode,
                                       String userEmail, String newStatus) {
            super(source);
            this.orderId = orderId;
            this.orderCode = orderCode;
            this.userEmail = userEmail;
            this.newStatus = newStatus;
        }
    }

    @Getter
    public static class PaymentCompletedEvent extends ApplicationEvent {
        private final Long orderId;
        private final String userEmail;
        private final BigDecimal amount;

        public PaymentCompletedEvent(Object source, Long orderId,
                                     String userEmail, BigDecimal amount) {
            super(source);
            this.orderId = orderId;
            this.userEmail = userEmail;
            this.amount = amount;
        }
    }
}
