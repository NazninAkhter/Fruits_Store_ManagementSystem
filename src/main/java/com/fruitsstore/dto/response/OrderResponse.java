package com.fruitsstore.dto.response;

import com.fruitsstore.model.Order;
import com.fruitsstore.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long orderId;
    private String orderNumber;
    private Long customerId;
    private BigDecimal totalAmount;
    private Order.OrderStatus status;
    private Order.PaymentStatus paymentStatus;
    private LocalDateTime orderDate;
    private String deliveryAddress;
    private List<OrderItem> items;
    private Integer totalItems;
    private BigDecimal grandTotal;


    public OrderResponse() {}


    public OrderResponse(Long orderId, String orderNumber, Long customerId, BigDecimal totalAmount,
                         Order.OrderStatus status, Order.PaymentStatus paymentStatus, LocalDateTime orderDate,
                         String deliveryAddress, List<OrderItem> items, Integer totalItems, BigDecimal grandTotal) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.orderDate = orderDate;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
        this.totalItems = totalItems;
        this.grandTotal = grandTotal;
    }


    public Long getOrderId() { return orderId; }
    public String getOrderNumber() { return orderNumber; }
    public Long getCustomerId() { return customerId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public Order.OrderStatus getStatus() { return status; }
    public Order.PaymentStatus getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public List<OrderItem> getItems() { return items; }
    public Integer getTotalItems() { return totalItems; }
    public BigDecimal getGrandTotal() { return grandTotal; }


    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public void setStatus(Order.OrderStatus status) { this.status = status; }
    public void setPaymentStatus(Order.PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }


    public static OrderResponseBuilder builder() {
        return new OrderResponseBuilder();
    }

    public static class OrderResponseBuilder {
        private Long orderId;
        private String orderNumber;
        private Long customerId;
        private BigDecimal totalAmount;
        private Order.OrderStatus status;
        private Order.PaymentStatus paymentStatus;
        private LocalDateTime orderDate;
        private String deliveryAddress;
        private List<OrderItem> items;
        private Integer totalItems;
        private BigDecimal grandTotal;

        public OrderResponseBuilder orderId(Long orderId) { this.orderId = orderId; return this; }
        public OrderResponseBuilder orderNumber(String orderNumber) { this.orderNumber = orderNumber; return this; }
        public OrderResponseBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public OrderResponseBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public OrderResponseBuilder status(Order.OrderStatus status) { this.status = status; return this; }
        public OrderResponseBuilder paymentStatus(Order.PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; return this; }
        public OrderResponseBuilder orderDate(LocalDateTime orderDate) { this.orderDate = orderDate; return this; }
        public OrderResponseBuilder deliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; return this; }
        public OrderResponseBuilder items(List<OrderItem> items) { this.items = items; return this; }
        public OrderResponseBuilder totalItems(Integer totalItems) { this.totalItems = totalItems; return this; }
        public OrderResponseBuilder grandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; return this; }

        public OrderResponse build() {
            return new OrderResponse(orderId, orderNumber, customerId, totalAmount, status, paymentStatus, orderDate, deliveryAddress, items, totalItems, grandTotal);
        }
    }


    public static OrderResponse fromOrder(Order o, List<OrderItem> items) {
        int total = items.stream().mapToInt(OrderItem::getQuantity).sum();
        return builder()
                .orderId(o.getId())
                .orderNumber(o.getOrderNumber())
                .customerId(o.getCustomerId())
                .totalAmount(o.getTotalAmount())
                .status(o.getStatus())
                .paymentStatus(o.getPaymentStatus())
                .orderDate(o.getOrderDate())
                .deliveryAddress(o.getDeliveryAddress())
                .items(items)
                .totalItems(total)
                .grandTotal(o.getTotalAmount())
                .build();
    }

    @Override
    public String toString() {
        return "OrderResponse{" +
                "orderId=" + orderId +
                ", orderNumber='" + orderNumber + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", paymentStatus=" + paymentStatus +
                ", totalItems=" + totalItems +
                ", grandTotal=" + grandTotal +
                '}';
    }
}