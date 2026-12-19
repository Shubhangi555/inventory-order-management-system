package com.shubhangi.inventorymanagement.service;

import com.shubhangi.inventorymanagement.dto.OrderItemRequest;
import com.shubhangi.inventorymanagement.dto.OrderItemResponse;
import com.shubhangi.inventorymanagement.dto.OrderRequest;
import com.shubhangi.inventorymanagement.dto.OrderResponse;
import com.shubhangi.inventorymanagement.entity.*;
import com.shubhangi.inventorymanagement.exception.InsufficientStockException;
import com.shubhangi.inventorymanagement.exception.ResourceNotFoundException;
import com.shubhangi.inventorymanagement.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // Create an order, deduct stock and record movements atomically.
    public OrderResponse createOrder(OrderRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + request.getCustomerId()
                ));

        // Reject duplicate product lines to keep stock calculations unambiguous.
        Set<Long> productIds = new HashSet<>();

        for (OrderItemRequest item : request.getItems()) {
            if (!productIds.add(item.getProductId())) {
                throw new IllegalArgumentException(
                        "Duplicate product in order: " + item.getProductId()
                );
            }
        }

        // Sort IDs so concurrent multi-product orders acquire locks consistently.
        List<Long> sortedProductIds = request.getItems().stream()
                .map(OrderItemRequest::getProductId)
                .sorted()
                .toList();

        List<Inventory> lockedInventories = new ArrayList<>();

        for (Long productId : sortedProductIds) {

            // Lock the inventory row until this transaction completes.
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory not found for product id: " + productId
                    ));

            if (inventory.getQuantity() <= 0) {
                throw new InsufficientStockException(
                        "Product has no available stock. Product ID: " + productId
                );
            }

            lockedInventories.add(inventory);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Validate quantities and calculate the total using database prices.
        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.getProductId()
                    ));

            Inventory inventory = lockedInventories.stream()
                    .filter(i -> i.getProduct().getId().equals(product.getId()))
                    .findFirst()
                    .orElseThrow();

            if (inventory.getQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName()
                                + ". Available quantity: " + inventory.getQuantity()
                );
            }

            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity())
            );

            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);

            orderItems.add(orderItem);
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CONFIRMED);

        // Save the order first so its generated ID can be used in stock references.
        Order savedOrder = orderRepository.save(order);

        for (int i = 0; i < orderItems.size(); i++) {

            OrderItem orderItem = orderItems.get(i);
            orderItem.setOrder(savedOrder);
            orderItemRepository.save(orderItem);

            Inventory inventory = lockedInventories.stream()
                    .filter(inv -> inv.getProduct().getId()
                            .equals(orderItem.getProduct().getId()))
                    .findFirst()
                    .orElseThrow();

            // Deduct stock while holding the pessimistic lock.
            inventory.setQuantity(
                    inventory.getQuantity() - orderItem.getQuantity()
            );

            // Record the stock deduction for audit history.
            StockMovement movement = new StockMovement();
            movement.setProduct(orderItem.getProduct());
            movement.setQuantity(orderItem.getQuantity());
            movement.setMovementType(StockMovementType.STOCK_OUT);
            movement.setReference("Order #" + savedOrder.getId());

            stockMovementRepository.save(movement);
        }

        return mapToOrderResponse(savedOrder, orderItems);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAllWithCustomer()
                .stream()
                .map(order -> mapToOrderResponse(
                        order,
                        orderItemRepository.findByOrderId(order.getId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findByIdWithCustomer(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId
                ));

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return mapToOrderResponse(order, items);
    }
    // Update order status and restore inventory when an order is cancelled.
public OrderResponse updateOrderStatus(
        Long orderId,
        OrderStatus newStatus
) {

    Order order = orderRepository.findByIdWithCustomer(orderId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Order not found with id: " + orderId
            ));

    OrderStatus currentStatus = order.getStatus();

    // Prevent repeated or invalid status transitions.
    if (currentStatus == OrderStatus.DELIVERED
            || currentStatus == OrderStatus.CANCELLED) {
        throw new IllegalArgumentException(
                "Cannot update an order with status: " + currentStatus
        );
    }

    boolean validTransition =
            (currentStatus == OrderStatus.CONFIRMED
                    && (newStatus == OrderStatus.SHIPPED
                    || newStatus == OrderStatus.CANCELLED))
            ||
            (currentStatus == OrderStatus.SHIPPED
                    && (newStatus == OrderStatus.DELIVERED
                    || newStatus == OrderStatus.CANCELLED));

    if (!validTransition) {
        throw new IllegalArgumentException(
                "Invalid order status transition: "
                        + currentStatus + " -> " + newStatus
        );
    }

    List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

    // Restore inventory only when the order is cancelled.
    if (newStatus == OrderStatus.CANCELLED) {

        // Lock inventory rows in ascending product ID order.
        List<Long> productIds = items.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .toList();

        List<Inventory> lockedInventories = new ArrayList<>();

        for (Long productId : productIds) {
            Inventory inventory = inventoryRepository
                    .findByProductIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory not found for product id: " + productId
                    ));

            lockedInventories.add(inventory);
        }

        for (OrderItem item : items) {

            Inventory inventory = lockedInventories.stream()
                    .filter(inv -> inv.getProduct().getId()
                            .equals(item.getProduct().getId()))
                    .findFirst()
                    .orElseThrow();

            // Return the cancelled order's quantity to available stock.
            inventory.setQuantity(
                    inventory.getQuantity() + item.getQuantity()
            );

            // Maintain an auditable record of the stock restoration.
            StockMovement movement = new StockMovement();
            movement.setProduct(item.getProduct());
            movement.setQuantity(item.getQuantity());
            movement.setMovementType(StockMovementType.STOCK_IN);
            movement.setReference("Cancellation of Order #" + orderId);

            stockMovementRepository.save(movement);
        }
    }

    order.setStatus(newStatus);

    Order updatedOrder = orderRepository.save(order);

    return mapToOrderResponse(updatedOrder, items);
}
    // Convert persistence entities into the API response DTO.
    private OrderResponse mapToOrderResponse(
            Order order,
            List<OrderItem> items
    ) {

        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getSku(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                itemResponses
        );
    }
}