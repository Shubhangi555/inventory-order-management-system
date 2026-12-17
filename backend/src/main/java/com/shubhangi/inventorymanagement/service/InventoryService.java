
package com.shubhangi.inventorymanagement.service;

import com.shubhangi.inventorymanagement.dto.InventoryRequest;
import com.shubhangi.inventorymanagement.dto.InventoryResponse;
import com.shubhangi.inventorymanagement.dto.ReorderLevelRequest;
import com.shubhangi.inventorymanagement.entity.Inventory;
import com.shubhangi.inventorymanagement.entity.Product;
import com.shubhangi.inventorymanagement.exception.DuplicateResourceException;
import com.shubhangi.inventorymanagement.exception.ResourceNotFoundException;
import com.shubhangi.inventorymanagement.repository.InventoryRepository;
import com.shubhangi.inventorymanagement.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    // Create an inventory record for an existing product.
    public InventoryResponse createInventory(InventoryRequest request) {

        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new DuplicateResourceException(
                    "Inventory already exists for this product"
            );
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + request.getProductId()
                ));

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(request.getQuantity());
        inventory.setReorderLevel(request.getReorderLevel());

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }

    // Retrieve all inventory records.
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Retrieve inventory by its ID.
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id
                ));

        return mapToResponse(inventory);
    }

    // Retrieve inventory using the associated product ID.
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product id: " + productId
                ));

        return mapToResponse(inventory);
    }

    // Update the reorder threshold without directly changing stock quantity.
    public InventoryResponse updateReorderLevel(
            Long id,
            ReorderLevelRequest request
    ) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + id
                ));

        inventory.setReorderLevel(request.getReorderLevel());

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return mapToResponse(updatedInventory);
    }

    // Convert Inventory entity into InventoryResponse DTO.
    private InventoryResponse mapToResponse(Inventory inventory) {

        Product product = inventory.getProduct();

        boolean lowStock = inventory.getQuantity()
                <= inventory.getReorderLevel();

        return new InventoryResponse(
                inventory.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                inventory.getQuantity(),
                inventory.getReorderLevel(),
                lowStock,
                inventory.getUpdatedAt()
        );
    }
}
