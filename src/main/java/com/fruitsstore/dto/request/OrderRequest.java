package com.fruitsstore.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OrderRequest {

    @NotNull(message = "Fruit ID is required")
    @Positive(message = "Fruit ID must be positive")
    private Long fruitId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    private String deliveryAddress;

    public OrderRequest() {}

    public OrderRequest(Long fruitId, Integer quantity, String deliveryAddress) {
        this.fruitId = fruitId;
        this.quantity = quantity;
        this.deliveryAddress = deliveryAddress;
    }


    public Long getFruitId() { return fruitId; }
    public void setFruitId(Long fruitId) { this.fruitId = fruitId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}