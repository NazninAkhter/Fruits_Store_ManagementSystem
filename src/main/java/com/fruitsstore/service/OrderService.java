package com.fruitsstore.service;

import com.fruitsstore.dto.request.OrderRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.dto.response.OrderResponse;
import com.fruitsstore.exception.ResourceNotFoundException;
import com.fruitsstore.model.*;
import com.fruitsstore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final FruitRepository fruitRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        FruitRepository fruitRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.fruitRepository = fruitRepository;
        this.customerRepository = customerRepository;
    }

    private String generateOrderNumber() {
        String timestamp = java.time.format.DateTimeFormatter
                .ofPattern("yyyyMMddHHmmss")
                .format(LocalDateTime.now());
        String uid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + timestamp + "-" + uid;
    }

    @Transactional
    public ApiResponse<OrderResponse> placeOrder(Long customerId, OrderRequest req) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Fruit fruit = fruitRepository.findById(req.getFruitId())
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + req.getFruitId()));

        if (fruit.getAvailableQuantity() == null || fruit.getAvailableQuantity() < req.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " +
                    (fruit.getAvailableQuantity() == null ? 0 : fruit.getAvailableQuantity()));
        }

        BigDecimal subtotal = fruit.getUnitPrice().multiply(BigDecimal.valueOf(req.getQuantity()));

        Order order = Order.builder()
                .customerId(customerId)
                .orderNumber(generateOrderNumber())
                .totalAmount(subtotal)
                .status(Order.OrderStatus.PENDING)
                .paymentStatus(Order.PaymentStatus.UNPAID)
                .deliveryAddress(req.getDeliveryAddress() != null ? req.getDeliveryAddress() : "Default")
                .build();

        order = orderRepository.save(order);

        OrderItem item = OrderItem.builder()
                .orderId(order.getId())
                .fruitId(fruit.getId())
                .quantity(req.getQuantity())
                .price(fruit.getUnitPrice())
                .build();

        orderRepository.saveOrderItem(item);
        fruitRepository.decreaseQuantity(fruit.getId(), req.getQuantity());

        List<OrderItem> items = orderRepository.findItemsByOrderId(order.getId());
        return ApiResponse.success(OrderResponse.fromOrder(order, items), "Order placed successfully");
    }

    public ApiResponse<List<OrderResponse>> getCustomerOrders(Long customerId) {
        List<OrderResponse> responses = orderRepository.findByCustomerId(customerId).stream()
                .map(order -> {
                    List<OrderItem> items = orderRepository.findItemsByOrderId(order.getId());
                    return OrderResponse.fromOrder(order, items);
                })
                .collect(Collectors.toList());
        return ApiResponse.success(responses, "Orders retrieved");
    }

    @Transactional
    public ApiResponse<OrderResponse> payBill(Long customerId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));


        if (!order.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("Order does not belong to this customer");
        }

        if (order.getPaymentStatus() == Order.PaymentStatus.PAID) {
            throw new RuntimeException("Order is already paid");
        }

        orderRepository.updatePaymentStatus(orderId, Order.PaymentStatus.PAID);
        orderRepository.updateOrderStatus(orderId, Order.OrderStatus.CONFIRMED);


        Order updated = orderRepository.findById(orderId).orElse(order);
        List<OrderItem> items = orderRepository.findItemsByOrderId(orderId);
        return ApiResponse.success(OrderResponse.fromOrder(updated, items), "Payment successful. Bill paid!");
    }
}
