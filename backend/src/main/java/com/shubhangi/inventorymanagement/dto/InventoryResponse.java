
package com.shubhangi.inventorymanagement.dto;

import java.time.LocalDateTime;

public class InventoryResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private Integer quantity;
    private Integer reorderLevel;
    private boolean lowStock;
    private LocalDateTime updatedAt;

    public InventoryResponse() {
    }

    public InventoryResponse(
            Long id,
            Long productId,
            String productName,
            String sku,
            Integer quantity,
            Integer reorderLevel,
            boolean lowStock,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.lowStock = lowStock;
        this.updatedAt = updatedAt;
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

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public boolean isLowStock() {
        return lowStock;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
