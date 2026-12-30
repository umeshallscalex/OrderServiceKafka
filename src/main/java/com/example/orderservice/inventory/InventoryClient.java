package com.example.orderservice.inventory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {
    private final RestClient restClient;

    public InventoryClient(@Value("${inventory.service.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public InventoryProduct getProduct(Long productId) {
        try {
            InventoryProduct product = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/{id}").build(productId))
                    .retrieve()
                    .body(InventoryProduct.class);
            if (product == null) {
                throw new IllegalStateException(
                        "Inventory returned an empty response for productId=" + productId);
            }
            return product;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found in inventory: " + productId,
                        exception);
            }
            throw exception;
        }
    }
}
