package com.example.orderservice.persistence;

import com.example.orderservice.model.OrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    private UUID orderId;

    @Column
    private Long productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 19, scale = 2, columnDefinition = "numeric(19,2) default 0 not null")
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 19, scale = 2, columnDefinition = "numeric(19,2) default 0 not null")
    private BigDecimal amount;

    @Convert(converter = OrderStatusConverter.class)
    @Column(nullable = false)
    private OrderStatus status;

    protected OrderEntity() {
    }

    public OrderEntity(
            UUID orderId,
            Long productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal amount,
            OrderStatus status
    ) {
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
        this.status = status;
    }

    public void updateStatus(OrderStatus status) {
        this.status = status;
    }
}
