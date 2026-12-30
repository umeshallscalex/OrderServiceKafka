package com.example.orderservice.messaging;

import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.persistence.OrderEntity;
import com.example.orderservice.persistence.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentStatusEventListener {
    private static final Logger logger = LoggerFactory.getLogger(PaymentStatusEventListener.class);
    private final OrderRepository orderRepository;

    public PaymentStatusEventListener(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(
            topics = "${payment.kafka.payment-topic:payment-topic}",
            groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consume(OrderEvent event) {
        OrderEntity order = orderRepository.findById(event.orderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found for payment status event: " + event.orderId()));
        order.updateStatus(event.status());
        orderRepository.save(order);
        logger.info("Updated order status from payment event: orderId={}, status={}",
                event.orderId(), event.status());
    }
}
