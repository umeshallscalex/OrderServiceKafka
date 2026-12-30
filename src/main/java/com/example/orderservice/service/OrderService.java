package com.example.orderservice.service;

import com.example.orderservice.api.PlaceOrderRequest;
import com.example.orderservice.inventory.InventoryClient;
import com.example.orderservice.inventory.InventoryProduct;
import com.example.orderservice.messaging.PaymentStatusEventListener;
import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.persistence.OrderEntity;
import com.example.orderservice.persistence.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String topic;

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    public OrderService(
            KafkaTemplate<String, OrderEvent> kafkaTemplate,
            @Value("${order.topic.name}") String topic,
            OrderRepository orderRepository,
            InventoryClient inventoryClient
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    public CompletableFuture<OrderEvent> placeOrder(PlaceOrderRequest request) {
        InventoryProduct product = inventoryClient.getProduct(request.productId());
        logger.info("Updated order status from payment event: name={}, stockQuantity={},price={} ",
                product.productName(), product.quantity(),product.unitPrice());
        if (product.productName() == null || product.productName().isBlank()
                || product.quantity() == null || product.quantity() < 0
                || product.unitPrice() == null || product.unitPrice().signum() <= 0) {
            throw new IllegalStateException(
                    "Inventory returned invalid product data for productId=" + request.productId());
        }
        if (product.quantity() < request.quantity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient inventory for productId=" + request.productId());
        }

        BigDecimal amount = product.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));
        OrderEvent order = new OrderEvent(
                UUID.randomUUID(),
                request.productId(),
                product.productName(),
                request.quantity(),
                product.unitPrice(),
                amount,
                OrderStatus.PENDING
        );
        orderRepository.save(new OrderEntity(
                order.orderId(),
                order.productId(),
                order.productName(),
                order.quantity(),
                order.unitPrice(),
                amount,
                order.status()
        ));

        return kafkaTemplate.send(topic, order.orderId().toString(), order)
                .thenApply(SendResult::getProducerRecord)
                .thenApply(ignored -> order);
    }
}
