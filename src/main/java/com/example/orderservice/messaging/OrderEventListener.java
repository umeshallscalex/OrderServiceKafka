package com.example.orderservice.messaging;

import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.persistence.OrderEntity;
import com.example.orderservice.persistence.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {
    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);
    private final OrderRepository orderRepository;

    public OrderEventListener(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(topics = "${order.topic.name}")
    public void consume(OrderEvent order) {
        orderRepository.save(new OrderEntity(
                order.orderId(),
                order.productName(),
                order.quantity(),
                order.status()
        ));
        logger.info("Consumed order event: orderId={}, status={}", order.orderId(), order.status());
    }
}
