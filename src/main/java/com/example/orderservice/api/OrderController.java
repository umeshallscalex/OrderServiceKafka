package com.example.orderservice.api;

import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<OrderEvent>> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        return orderService.placeOrder(request)
                .thenApply(order -> ResponseEntity.accepted()
                        .location(URI.create("/api/orders/" + order.orderId()))
                        .body(order));
    }
}
