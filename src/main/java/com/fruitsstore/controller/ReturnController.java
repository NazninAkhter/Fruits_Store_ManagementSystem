package com.fruitsstore.controller;

import com.fruitsstore.dto.request.ReturnRequest;
import com.fruitsstore.dto.response.ApiResponse;
import com.fruitsstore.model.Return;
import com.fruitsstore.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/returns")
public class ReturnController {

    private final ReturnService returnService;

    @Autowired
    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Return>> requestReturn(
            @RequestAttribute("customerId") Long cid,
            @Valid @RequestBody ReturnRequest req) {
        return ResponseEntity.status(201).body(returnService.requestReturn(cid, req));
    }


    @GetMapping("/my-returns")
    public ResponseEntity<ApiResponse<List<Return>>> getMyReturns(
            @RequestAttribute("customerId") Long cid) {
        return ResponseEntity.ok(returnService.getCustomerReturns(cid));
    }
}
