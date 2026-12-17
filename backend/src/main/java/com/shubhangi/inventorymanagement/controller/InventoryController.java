
package com.shubhangi.inventorymanagement.controller;

import com.shubhangi.inventorymanagement.dto.InventoryRequest;
import com.shubhangi.inventorymanagement.dto.InventoryResponse;
import com.shubhangi.inventorymanagement.dto.ReorderLevelRequest;
import com.shubhangi.inventorymanagement.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Create inventory for a product.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse createInventory(
            @Valid @RequestBody InventoryRequest request
    ) {
        return inventoryService.createInventory(request);
    }

    // Retrieve all inventory records.
    @GetMapping
    public List<InventoryResponse> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    // Retrieve inventory by inventory ID.
    @GetMapping("/{id}")
    public InventoryResponse getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id);
    }

    // Retrieve inventory by product ID.
    @GetMapping("/product/{productId}")
    public InventoryResponse getInventoryByProductId(
            @PathVariable Long productId
    ) {
        return inventoryService.getInventoryByProductId(productId);
    }

    // Update the reorder threshold.
    @PatchMapping("/{id}/reorder-level")
    public InventoryResponse updateReorderLevel(
            @PathVariable Long id,
            @Valid @RequestBody ReorderLevelRequest request
    ) {
        return inventoryService.updateReorderLevel(id, request);
    }
}
