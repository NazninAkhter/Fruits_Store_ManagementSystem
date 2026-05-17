package com.fruitsstore.controller;

import com.fruitsstore.dto.request.FruitRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.model.Customer;
import com.fruitsstore.model.Fruit;
import com.fruitsstore.model.Return;
import com.fruitsstore.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }


    @GetMapping("/fruits")
    public ResponseEntity<ApiResponse<List<Fruit>>> getAllFruits() {
        return ResponseEntity.ok(adminService.getAllFruits());
    }


    @PostMapping("/fruits")
    public ResponseEntity<ApiResponse<Fruit>> addFruit(@Valid @RequestBody FruitRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addFruit(req));
    }


    @PatchMapping("/fruits/{id}/price")
    public ResponseEntity<ApiResponse<Fruit>> updatePrice(
            @PathVariable("id") Long id,
            @RequestParam("price") BigDecimal price) {
        return ResponseEntity.ok(adminService.updateFruitPrice(id, price));
    }


    @PatchMapping("/fruits/{id}/stock")
    public ResponseEntity<ApiResponse<Fruit>> updateStock(
            @PathVariable("id") Long id,
            @RequestParam("qty") Integer qty,
            @RequestParam(value = "increase", defaultValue = "true") boolean increase) {
        return ResponseEntity.ok(adminService.updateFruitStock(id, qty, increase));
    }


    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<Customer>>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }


    @GetMapping("/returns")
    public ResponseEntity<ApiResponse<List<Return>>> getAllReturns() {
        return ResponseEntity.ok(adminService.getAllReturns());
    }


    @PatchMapping("/returns/{id}/process")
    public ResponseEntity<ApiResponse<Return>> processReturn(
            @PathVariable("id") Long id,
            @RequestParam("status") Return.ReturnStatus status,
            @RequestParam(value = "approve", required = false) Boolean approve) {
        return ResponseEntity.ok(adminService.processReturn(id, status, approve));
    }
}
