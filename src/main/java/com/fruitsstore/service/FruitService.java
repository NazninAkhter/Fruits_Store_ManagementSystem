package com.fruitsstore.service;

import com.fruitsstore.dto.request.FruitRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.exception.ResourceNotFoundException;
import com.fruitsstore.model.Fruit;
import com.fruitsstore.repository.FruitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FruitService {

    private final FruitRepository fruitRepository;


    @Autowired
    public FruitService(FruitRepository fruitRepository) {
        this.fruitRepository = fruitRepository;
    }

    public ApiResponse<List<Fruit>> getAllAvailableFruits() {
        return ApiResponse.success(fruitRepository.findAllAvailable(), "Fruits retrieved");
    }

    public ApiResponse<Fruit> getFruitById(Long id) {
        return ApiResponse.success(
                fruitRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id)),
                "Fruit found"
        );
    }

    @Transactional
    public ApiResponse<Fruit> addFruit(FruitRequest req) {
        if (fruitRepository.findByName(req.getName()).isPresent())
            throw new RuntimeException("Fruit name already exists");

        Fruit f = Fruit.builder()
                .name(req.getName())
                .availableQuantity(req.getAvailableQuantity())
                .unitPrice(req.getUnitPrice())
                .description(req.getDescription())
                .imageUrl(req.getImageUrl())
                .isAvailable(true)
                .build();

        return ApiResponse.success(fruitRepository.save(f), "Fruit added");
    }

    @Transactional
    public ApiResponse<Fruit> updatePrice(Long id, BigDecimal price) {
        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be > 0");

        fruitRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id));
        fruitRepository.updatePrice(id, price);
        return ApiResponse.success(null, "Price updated");
    }

    @Transactional
    public ApiResponse<Fruit> updateAvailability(Long id, boolean available) {
        fruitRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id));
        fruitRepository.updateAvailability(id, available);
        return ApiResponse.success(null, "Availability updated");
    }

    @Transactional
    public ApiResponse<Fruit> updateStock(Long id, int qty, boolean increase) {
        fruitRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fruit not found: " + id));
        if (!increase && !fruitRepository.updateQuantity(id, qty, false))
            throw new RuntimeException("Insufficient stock");

        fruitRepository.updateQuantity(id, qty, increase);
        return ApiResponse.success(null, "Stock updated");
    }
}