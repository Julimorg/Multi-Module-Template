package com.ecommerce.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ─── Common ───────────────────────────────────────
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "EC000", "Internal server error"),
    VALIDATION_FAILED    (HttpStatus.BAD_REQUEST,           "EC001", "Validation failed"),
    RESOURCE_NOT_FOUND   (HttpStatus.NOT_FOUND,             "EC002", "Resource not found"),
    ACCESS_DENIED        (HttpStatus.FORBIDDEN,             "EC003", "Access denied"),

    // ─── Auth ─────────────────────────────────────────
    INVALID_CREDENTIALS  (HttpStatus.UNAUTHORIZED,  "EA001", "Invalid email or password"),
    TOKEN_EXPIRED        (HttpStatus.UNAUTHORIZED,  "EA002", "Token has expired"),
    TOKEN_INVALID        (HttpStatus.UNAUTHORIZED,  "EA003", "Token is invalid"),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED,  "EA004", "Refresh token is invalid"),

    // ─── User ─────────────────────────────────────────
    USER_NOT_FOUND       (HttpStatus.NOT_FOUND,     "EU001", "User not found"),
    EMAIL_ALREADY_EXISTS (HttpStatus.CONFLICT,      "EU002", "Email already exists"),

    // ─── Product ──────────────────────────────────────
    PRODUCT_NOT_FOUND    (HttpStatus.NOT_FOUND,     "EP001", "Product not found"),
    PRODUCT_OUT_OF_STOCK (HttpStatus.BAD_REQUEST,   "EP002", "Product is out of stock"),
    CATEGORY_NOT_FOUND   (HttpStatus.NOT_FOUND,     "EP003", "Category not found"),

    // ─── Order ────────────────────────────────────────
    ORDER_NOT_FOUND      (HttpStatus.NOT_FOUND,     "EO001", "Order not found"),
    ORDER_CANNOT_CANCEL  (HttpStatus.BAD_REQUEST,   "EO002", "Order cannot be cancelled"),
    CART_EMPTY           (HttpStatus.BAD_REQUEST,   "EO003", "Cart is empty"),

    // ─── Invoice ──────────────────────────────────────
    INVOICE_NOT_FOUND    (HttpStatus.NOT_FOUND,     "EI001", "Invoice not found"),
    INVOICE_GEN_FAILED   (HttpStatus.INTERNAL_SERVER_ERROR, "EI002", "Failed to generate invoice");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
