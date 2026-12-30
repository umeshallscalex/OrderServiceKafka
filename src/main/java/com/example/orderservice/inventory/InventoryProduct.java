package com.example.orderservice.inventory;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.Column;

import java.math.BigDecimal;

public record InventoryProduct(
        String productName,
        Integer quantity,
        BigDecimal unitPrice
) {
}
