package com.example.orderservice.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PlaceOrderRequest(
        @NotBlank String productName,
        @Positive int quantity
) {
}
