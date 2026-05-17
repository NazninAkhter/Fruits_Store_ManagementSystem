package com.fruitsstore.model;

import java.math.BigDecimal;

public class OrderItem {
    private Long id;
    private Long orderId;
    private Long fruitId;
    private Integer quantity;
    private BigDecimal price;  // ✅ This field needs getters/setters


    public OrderItem() {}

    public OrderItem(Long id, Long orderId, Long fruitId, Integer quantity, BigDecimal price) {
        this.id = id;
        this.orderId = orderId;
        this.fruitId = fruitId;
        this.quantity = quantity;
        this.price = price;
    }


    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getFruitId() {
        return fruitId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {  // ✅ THIS WAS MISSING
        return price;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setFruitId(Long fruitId) {
        this.fruitId = fruitId;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setPrice(BigDecimal price) {  // ✅ THIS WAS MISSING
        this.price = price;
    }


    public BigDecimal getSubtotal() {
        if (price != null && quantity != null) {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }


    public static OrderItemBuilder builder() {
        return new OrderItemBuilder();
    }

    public static class OrderItemBuilder {
        private Long id, orderId, fruitId;
        private Integer quantity;
        private BigDecimal price;

        public OrderItemBuilder id(Long id) { this.id = id; return this; }
        public OrderItemBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public OrderItemBuilder fruitId(Long fruitId) { this.fruitId = fruitId; return this; }
        public OrderItemBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public OrderItemBuilder price(BigDecimal price) { this.price = price; return this; }

        public OrderItem build() {
            return new OrderItem(id, orderId, fruitId, quantity, price);
        }
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", fruitId=" + fruitId +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}