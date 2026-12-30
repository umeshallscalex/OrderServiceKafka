package com.example.orderservice.model;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderEvent(
        UUID orderId,
        Long productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal amount,
        OrderStatus status
) {
}
