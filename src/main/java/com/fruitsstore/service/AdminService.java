package com.fruitsstore.service;

import com.fruitsstore.dto.request.FruitRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.exception.DuplicateResourceException;
import com.fruitsstore.exception.ResourceNotFoundException;
import com.fruitsstore.model.Customer;
import com.fruitsstore.model.Fruit;
import com.fruitsstore.model.OrderItem;
import com.fruitsstore.model.Return;
import com.fruitsstore.repository.CustomerRepository;
import com.fruitsstore.repository.FruitRepository;
import com.fruitsstore.repository.OrderRepository;
import com.fruitsstore.repository.ReturnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final FruitRepository fruitRepository;
    private final CustomerRepository customerRepository;
    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public AdminService(FruitRepository fruitRepository,
                        CustomerRepository customerRepository,
                        ReturnRepository returnRepository,
                        OrderRepository orderRepository) {
        this.fruitRepository = fruitRepository;
        this.customerRepository = customerRepository;
        this.returnRepository = returnRepository;
        this.orderRepository = orderRepository;
    }

    public ApiResponse<List<Fruit>> getAllFruits() {
        return ApiResponse.success(fruitRepository.findAll(), "All fruits retrieved");
    }

    @Transactional
    public ApiResponse<Fruit> addFruit(FruitRequest req) {
        if (fruitRepository.findByName(req.getName()).isPresent())
            throw new DuplicateResourceException("Fruit with name '" + req.getName() + "' already exists");

        Fruit f = Fruit.builder()
                .name(req.getName())
                .availableQuantity(req.getAvailableQuantity())
                .unitPrice(req.getUnitPrice())
                .description(req.getDescription())
                .imageUrl(req.getImageUrl())
                .isAvailable(true)
                .build();

        Fruit saved = fruitRepository.save(f);
        return ApiResponse.success(saved, "Fruit added successfully");
    }

    @Transactional
    public ApiResponse<Fruit> updateFruitPrice(Long id, BigDecimal price) {
        Fruit existing = fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id));
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be greater than 0");
        fruitRepository.updatePrice(id, price);
        existing.setUnitPrice(price);
        return ApiResponse.success(existing, "Price updated successfully");
    }

    @Transactional
    public ApiResponse<Fruit> updateFruitStock(Long id, Integer qty, boolean increase) {
        Fruit existing = fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id));
        if (qty == null || qty <= 0)
            throw new IllegalArgumentException("Quantity must be greater than 0");
        boolean ok = fruitRepository.updateQuantity(id, qty, increase);
        if (!ok && !increase)
            throw new RuntimeException("Insufficient stock to decrease by " + qty);
        int newQty = increase
                ? existing.getAvailableQuantity() + qty
                : existing.getAvailableQuantity() - qty;
        existing.setAvailableQuantity(newQty);
        return ApiResponse.success(existing, "Stock updated successfully");
    }

    public ApiResponse<List<Customer>> getAllCustomers() {
        List<Customer> list = customerRepository.findAll();
        list.forEach(c -> c.setPassword(null)); // never expose password
        return ApiResponse.success(list, "Customers retrieved");
    }

    public ApiResponse<List<Return>> getAllReturns() {
        return ApiResponse.success(returnRepository.findAll(), "Returns retrieved");
    }

    @Transactional
    public ApiResponse<Return> processReturn(Long returnId, Return.ReturnStatus status, Boolean approve) {
        Return returnObj = returnRepository.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("Return not found: " + returnId));

        if (status == Return.ReturnStatus.APPROVED && Boolean.TRUE.equals(approve)) {
            OrderItem item = orderRepository.findItemById(returnObj.getOrderItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order item not found"));
            returnRepository.updateRefundAmount(returnId, item.getSubtotal());
            fruitRepository.updateQuantity(item.getFruitId(), item.getQuantity(), true);
        }

        returnRepository.updateReturnStatus(returnId, status);
        returnObj.setStatus(status);
        return ApiResponse.success(returnObj, "Return " + status.name().toLowerCase());
    }
}
