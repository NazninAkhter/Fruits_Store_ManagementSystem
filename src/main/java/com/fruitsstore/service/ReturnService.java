package com.fruitsstore.service;

import com.fruitsstore.dto.request.ReturnRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.exception.InvalidReturnException;
import com.fruitsstore.exception.ResourceNotFoundException;
import com.fruitsstore.model.*;
import com.fruitsstore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReturnService {

    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;
    private final FruitRepository fruitRepository;

    @Value("${app.valid-return-reasons}")
    private String validReturnReasons;

    @Autowired
    public ReturnService(ReturnRepository returnRepository,
                         OrderRepository orderRepository,
                         FruitRepository fruitRepository) {
        this.returnRepository = returnRepository;
        this.orderRepository = orderRepository;
        this.fruitRepository = fruitRepository;
    }

    private Set<String> getValidReasons() {
        return Arrays.stream(validReturnReasons.split(",")).map(String::trim).collect(Collectors.toSet());
    }


    @Transactional
    public ApiResponse<Return> requestReturn(Long customerId, ReturnRequest req) {
        if (!getValidReasons().contains(req.getReason().toUpperCase())) {
            throw new InvalidReturnException("Invalid reason. Allowed: " + validReturnReasons);
        }


        OrderItem orderItem = orderRepository.findItemById(req.getOrderItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found: " + req.getOrderItemId()));


        Order order = orderRepository.findById(orderItem.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("Order does not belong to this customer");
        }


        Return returnRequest = new Return();
        returnRequest.setOrderItemId(req.getOrderItemId());
        returnRequest.setCustomerId(customerId);
        returnRequest.setReason(req.getReason().toUpperCase());
        returnRequest.setDescription(req.getDescription());
        returnRequest.setStatus(Return.ReturnStatus.PENDING);

        return ApiResponse.success(returnRepository.save(returnRequest), "Return requested");
    }

    public ApiResponse<List<Return>> getCustomerReturns(Long customerId) {
        return ApiResponse.success(returnRepository.findByCustomerId(customerId), "Returns retrieved");
    }

    @Transactional
    public ApiResponse<Return> processReturn(Long returnId, Return.ReturnStatus status, Boolean approve) {
        Return r = returnRepository.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("Return not found"));

        if (status == Return.ReturnStatus.APPROVED && approve) {
            OrderItem item = orderRepository.findItemById(r.getOrderItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order item not found"));

            returnRepository.updateRefundAmount(returnId, item.getSubtotal());
            fruitRepository.updateQuantity(item.getFruitId(), item.getQuantity(), true);
        }

        returnRepository.updateReturnStatus(returnId, status);
        return ApiResponse.success(r, "Return " + status.name().toLowerCase());
    }
}