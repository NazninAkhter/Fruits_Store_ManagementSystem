package com.fruitsstore.controller;

import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.model.Fruit;
import com.fruitsstore.service.FruitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fruits")
public class FruitController {

    private final FruitService fruitService;

    @Autowired
    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Fruit>>> getAllFruits() {
        return ResponseEntity.ok(fruitService.getAllAvailableFruits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Fruit>> getFruitById(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(fruitService.getFruitById(id));
    }
}
