package com.fruitsstore.controller;

import com.fruitsstore.dto.request.OrderRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.dto.response.OrderResponse;
import com.fruitsstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestAttribute("customerId") Long cid,
            @Valid @RequestBody OrderRequest req) {
        return ResponseEntity.status(201).body(orderService.placeOrder(cid, req));
    }


    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(
            @RequestAttribute("customerId") Long cid) {
        return ResponseEntity.ok(orderService.getCustomerOrders(cid));
    }


    @PostMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<OrderResponse>> payBill(
            @RequestAttribute("customerId") Long cid,
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.payBill(cid, id));
    }
}
