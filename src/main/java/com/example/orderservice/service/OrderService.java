package com.example.orderservice.service;

import com.example.orderservice.api.PlaceOrderRequest;
import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.model.OrderStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderService {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String topic;

    public OrderService(
            KafkaTemplate<String, OrderEvent> kafkaTemplate,
            @Value("${order.topic.name}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<OrderEvent> placeOrder(PlaceOrderRequest request) {
        OrderEvent order = new OrderEvent(
                UUID.randomUUID(),
                request.productName(),
                request.quantity(),
                OrderStatus.Pending
        );

        return kafkaTemplate.send(topic, order.orderId().toString(), order)
                .thenApply(SendResult::getProducerRecord)
                .thenApply(ignored -> order);
    }
}
