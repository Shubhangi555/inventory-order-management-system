
package com.shubhangi.inventorymanagement.service;

import com.shubhangi.inventorymanagement.dto.StockMovementRequest;
import com.shubhangi.inventorymanagement.dto.StockMovementResponse;
import com.shubhangi.inventorymanagement.entity.Inventory;
import com.shubhangi.inventorymanagement.entity.Product;
import com.shubhangi.inventorymanagement.entity.StockMovement;
import com.shubhangi.inventorymanagement.entity.StockMovementType;
import com.shubhangi.inventorymanagement.exception.ResourceNotFoundException;
import com.shubhangi.inventorymanagement.repository.InventoryRepository;
import com.shubhangi.inventorymanagement.repository.ProductRepository;
import com.shubhangi.inventorymanagement.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shubhangi.inventorymanagement.exception.InsufficientStockException;

import java.util.List;

@Service
@Transactional
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public StockMovementService(
            StockMovementRepository stockMovementRepository,
            InventoryRepository inventoryRepository,
            ProductRepository productRepository
    ) {
        this.stockMovementRepository = stockMovementRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    // Process a stock addition or deduction.
    public StockMovementResponse createStockMovement(
            StockMovementRequest request
    ) {

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + request.getProductId()
                ));

        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product id: "
                                + request.getProductId()
                ));

        int currentQuantity = inventory.getQuantity();
        int movementQuantity = request.getQuantity();

        if (request.getMovementType() == StockMovementType.STOCK_IN) {

            inventory.setQuantity(currentQuantity + movementQuantity);

        } else if (request.getMovementType() == StockMovementType.STOCK_OUT) {

            if (currentQuantity < movementQuantity) {
                throw new InsufficientStockException(
                        "Insufficient stock. Available quantity: "
                                + currentQuantity
                );
            }

            inventory.setQuantity(currentQuantity - movementQuantity);
        }

        inventoryRepository.save(inventory);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setQuantity(movementQuantity);
        movement.setMovementType(request.getMovementType());
        movement.setReference(request.getReference());

        StockMovement savedMovement =
                stockMovementRepository.save(movement);

        return mapToResponse(savedMovement, inventory.getQuantity());
    }

    // Retrieve all stock movements.
    @Transactional(readOnly = true)
    public List<StockMovementResponse> getAllStockMovements() {

        return stockMovementRepository.findAll()
                .stream()
                .map(movement -> {
                    Integer currentStock = inventoryRepository
                            .findByProductId(movement.getProduct().getId())
                            .map(Inventory::getQuantity)
                            .orElse(0);

                    return mapToResponse(movement, currentStock);
                })
                .toList();
    }

    // Retrieve stock movements for a particular product.
    @Transactional(readOnly = true)
    public List<StockMovementResponse> getStockMovementsByProductId(
            Long productId
    ) {

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException(
                    "Product not found with id: " + productId
            );
        }

        return stockMovementRepository.findByProductId(productId)
                .stream()
                .map(movement -> {
                    Integer currentStock = inventoryRepository
                            .findByProductId(productId)
                            .map(Inventory::getQuantity)
                            .orElse(0);

                    return mapToResponse(movement, currentStock);
                })
                .toList();
    }

    // Convert StockMovement entity into response DTO.
    private StockMovementResponse mapToResponse(
            StockMovement movement,
            Integer currentStock
    ) {

        Product product = movement.getProduct();

        return new StockMovementResponse(
                movement.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                movement.getQuantity(),
                movement.getMovementType(),
                movement.getReference(),
                currentStock,
                movement.getCreatedAt()
        );
    }
}
