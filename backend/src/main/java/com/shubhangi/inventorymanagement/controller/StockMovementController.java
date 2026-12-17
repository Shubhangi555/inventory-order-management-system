
package com.shubhangi.inventorymanagement.controller;

import com.shubhangi.inventorymanagement.dto.StockMovementRequest;
import com.shubhangi.inventorymanagement.dto.StockMovementResponse;
import com.shubhangi.inventorymanagement.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(
            StockMovementService stockMovementService
    ) {
        this.stockMovementService = stockMovementService;
    }

    // Create a stock addition or deduction.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse createStockMovement(
            @Valid @RequestBody StockMovementRequest request
    ) {
        return stockMovementService.createStockMovement(request);
    }

    // Retrieve all stock movement records.
    @GetMapping
    public List<StockMovementResponse> getAllStockMovements() {
        return stockMovementService.getAllStockMovements();
    }

    // Retrieve movement history for a particular product.
    @GetMapping("/product/{productId}")
    public List<StockMovementResponse> getStockMovementsByProductId(
            @PathVariable Long productId
    ) {
        return stockMovementService.getStockMovementsByProductId(productId);
    }
}
