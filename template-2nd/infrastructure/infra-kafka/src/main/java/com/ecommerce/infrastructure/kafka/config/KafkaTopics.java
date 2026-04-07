package com.ecommerce.infrastructure.kafka.config;

public final class KafkaTopics {

    private KafkaTopics() {}

    // ─── Order Topics ─────────────────────────────────
    public static final String ORDER_CREATED        = "ecommerce.order.created";
    public static final String ORDER_STATUS_CHANGED = "ecommerce.order.status-changed";
    public static final String ORDER_CANCELLED      = "ecommerce.order.cancelled";

    // ─── User Topics ──────────────────────────────────
    public static final String USER_REGISTERED      = "ecommerce.user.registered";
    public static final String USER_PASSWORD_RESET  = "ecommerce.user.password-reset";

    // ─── Product Topics ───────────────────────────────
    public static final String PRODUCT_OUT_OF_STOCK = "ecommerce.product.out-of-stock";

    // ─── Invoice Topics ───────────────────────────────
    public static final String INVOICE_GENERATED    = "ecommerce.invoice.generated";
}
