package com.example.orderservice.model;

import java.util.UUID;

public record OrderEvent(UUID orderId, String productName, int quantity, OrderStatus status) {
}
