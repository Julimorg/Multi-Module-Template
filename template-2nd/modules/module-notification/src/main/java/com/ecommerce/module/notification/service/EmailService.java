package com.ecommerce.module.notification.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    private static final String FROM = "noreply@ecommerce.com";

    // ─── Email xác nhận đơn hàng ─────────────────────
    @Async
    public void sendOrderConfirmation(String to, String orderCode, BigDecimal total) {
        Context ctx = new Context();
        ctx.setVariable("orderCode", orderCode);
        ctx.setVariable("total", total);

        sendHtmlEmail(to,
                "Xác nhận đơn hàng " + orderCode,
                "emails/order-confirmation",    // resources/templates/emails/order-confirmation.html
                ctx
        );
    }

    // ─── Email cập nhật trạng thái ───────────────────
    @Async
    public void sendOrderStatusUpdate(String to, String orderCode,
                                      String newStatus, String message) {
        Context ctx = new Context();
        ctx.setVariable("orderCode", orderCode);
        ctx.setVariable("status",  newStatus);
        ctx.setVariable("message", message);

        sendHtmlEmail(to,
                "Cập nhật đơn hàng " + orderCode,
                "emails/order-status",
                ctx
        );
    }

    // ─── Email chào mừng ─────────────────────────────
    @Async
    public void sendWelcomeEmail(String to, String fullName) {
        Context ctx = new Context();
        ctx.setVariable("fullName", fullName);

        sendHtmlEmail(to, "Chào mừng bạn đến với Ecommerce!", "emails/welcome", ctx);
    }

    // ─── Email reset mật khẩu ────────────────────────
    @Async
    public void sendPasswordReset(String to, String resetLink) {
        Context ctx = new Context();
        ctx.setVariable("resetLink", resetLink);

        sendHtmlEmail(to, "Đặt lại mật khẩu", "emails/password-reset", ctx);
    }

    // ─── Private helper ───────────────────────────────
    private void sendHtmlEmail(String to, String subject,
                               String template, Context ctx) {
        try {
            String html = templateEngine.process(template, ctx);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(FROM);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Email sent: to={}, subject={}", to, subject);

        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
