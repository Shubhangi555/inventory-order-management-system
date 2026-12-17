
package com.shubhangi.inventorymanagement.dto;

import com.shubhangi.inventorymanagement.entity.StockMovementType;
import java.time.LocalDateTime;

public class StockMovementResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private Integer quantity;
    private StockMovementType movementType;
    private String reference;
    private Integer currentStock;
    private LocalDateTime createdAt;

    public StockMovementResponse() {
    }

    public StockMovementResponse(
            Long id,
            Long productId,
            String productName,
            String sku,
            Integer quantity,
            StockMovementType movementType,
            String reference,
            Integer currentStock,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.quantity = quantity;
        this.movementType = movementType;
        this.reference = reference;
        this.currentStock = currentStock;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public StockMovementType getMovementType() {
        return movementType;
    }

    public String getReference() {
        return reference;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
