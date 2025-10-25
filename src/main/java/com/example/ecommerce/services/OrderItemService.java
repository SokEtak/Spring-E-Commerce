package com.example.ecommerce.services;

import com.example.ecommerce.dtos.OrderItemDto;
import com.example.ecommerce.mappers.OrderItemMapper;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.models.OrderItem;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.repositories.OrderItemRepository;
import com.example.ecommerce.repositories.OrderRepository;
import com.example.ecommerce.repositories.ProductRepository;
import jakarta.persistence.EntityNotFoundException; // Import this for cleaner error handling
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderItemMapper orderItemMapper;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderItemService(OrderItemRepository orderItemRepository, OrderItemMapper orderItemMapper,
                            OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderItemMapper = orderItemMapper;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // ... (getOrderItems, addOrderItem, addOrderItemsBatch, getOrderItem are unchanged) ...
    public ResponseEntity<List<OrderItemDto>> getOrderItems(String sortBy, String direction) {
        if (!Set.of("id", "orderId", "productId", "quantity", "unitPrice").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }
        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        List<OrderItemDto> orderItems = orderItemRepository.findAll(sort)
                .stream()
                .map(orderItemMapper::toDto)
                .toList();
        return ResponseEntity.ok(orderItems);
    }

    @Transactional
    public ResponseEntity<?> addOrderItem(OrderItemDto orderItemDto) {
        Order order = orderRepository.findById(orderItemDto.getOrderId())
                .orElse(null);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Order ID " + orderItemDto.getOrderId() + " does not exist"));
        }

        Product product = productRepository.findById(orderItemDto.getProductId())
                .orElse(null);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Product ID " + orderItemDto.getProductId() + " does not exist"));
        }

        if (product.getStockQuantity() < orderItemDto.getQuantity()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Not enough stock for " + product.getName() + ". Requested: " + orderItemDto.getQuantity() + ", Available: " + product.getStockQuantity()));
        }

        if (orderItemRepository.existsByOrderAndProduct(order, product)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Product '" + product.getName() + "' already exists in Order ID " + order.getId()));
        }

        OrderItem orderItem = orderItemMapper.toEntity(orderItemDto, order, product);
        OrderItem savedOrderItem = orderItemRepository.save(orderItem);

        product.setStockQuantity(product.getStockQuantity() - savedOrderItem.getQuantity());
        productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED).body(orderItemMapper.toDto(savedOrderItem));
    }

    @Transactional
    public ResponseEntity<?> addOrderItemsBatch(List<OrderItemDto> orderItemDtos) {
        List<OrderItemDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<OrderItem> itemsToSave = new ArrayList<>();

        Set<Integer> orderIds = orderItemDtos.stream().map(OrderItemDto::getOrderId).collect(Collectors.toSet());
        Set<Integer> productIds = orderItemDtos.stream().map(OrderItemDto::getProductId).collect(Collectors.toSet());

        Map<Integer, Order> orderMap = orderRepository.findAllById(orderIds).stream()
                .collect(Collectors.toMap(Order::getId, o -> o));
        Map<Integer, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        Set<String> processedKeys = new HashSet<>();
        Map<Product, Integer> stockUpdates = new HashMap<>();

        for (OrderItemDto dto : orderItemDtos) {
            Order order = orderMap.get(dto.getOrderId());
            Product product = productMap.get(dto.getProductId());
            String reason = null;
            int requestedInBatch = stockUpdates.getOrDefault(product, 0);

            if (order == null) {
                reason = "Order ID " + dto.getOrderId() + " does not exist";
            } else if (product == null) {
                reason = "Product ID " + dto.getProductId() + " does not exist";
            }
            else if (product.getStockQuantity() < (dto.getQuantity() + requestedInBatch)) {
                reason = "Not enough stock for " + product.getName() + ". Available: " + product.getStockQuantity() + ", Requested: " + (dto.getQuantity() + requestedInBatch);
            }
            else if (orderItemRepository.existsByOrderAndProduct(order, product)) {
                reason = "Product '" + product.getName() + "' already exists in Order ID " + order.getId();
            } else {
                String uniqueKey = dto.getOrderId() + ":" + dto.getProductId();
                if (!processedKeys.add(uniqueKey)) {
                    reason = "Duplicate entry in batch for Product '" + product.getName() + "' in Order ID " + order.getId();
                }
            }

            if (reason != null) {
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
            } else {
                itemsToSave.add(orderItemMapper.toEntity(dto, order, product));
                stockUpdates.put(product, requestedInBatch + dto.getQuantity());
            }
        }

        if (!itemsToSave.isEmpty()) {
            var savedItems = orderItemRepository.saveAll(itemsToSave);
            createdDtos = savedItems.stream()
                    .map(orderItemMapper::toDto)
                    .toList();

            for (Map.Entry<Product, Integer> entry : stockUpdates.entrySet()) {
                Product product = entry.getKey();
                Integer totalQuantityToSubtract = entry.getValue();
                product.setStockQuantity(product.getStockQuantity() - totalQuantityToSubtract);
            }
            productRepository.saveAll(stockUpdates.keySet());
        }

        Map<String, Object> responseBody = Map.of(
                "created", createdDtos,
                "conflicted", conflictingItems
        );

        if (!createdDtos.isEmpty() && conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } else if (createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(responseBody);
        } else if (!createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(responseBody);
        } else {
            return ResponseEntity.ok(responseBody);
        }
    }

    public ResponseEntity<OrderItemDto> getOrderItem(int id) {
        return orderItemRepository.findById(id)
                .map(orderItem -> ResponseEntity.ok(orderItemMapper.toDto(orderItem)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Transactional
    public ResponseEntity<?> updateOrderItem(int id, OrderItemDto orderItemDto) {
        // 1. Find the existing OrderItem
        return orderItemRepository.findById(id)
                .map(existingOrderItem -> {

                    // 2. Validate Order and new Product exist
                    Order order = orderRepository.findById(orderItemDto.getOrderId())
                            .orElse(null);
                    if (order == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Order ID " + orderItemDto.getOrderId() + " does not exist"));
                    }

                    Product newProduct = productRepository.findById(orderItemDto.getProductId())
                            .orElse(null);
                    if (newProduct == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Product ID " + orderItemDto.getProductId() + " does not exist"));
                    }

                    // 3. Duplicate Check (if product or order changed)
                    boolean productOrOrderChanged = existingOrderItem.getProduct().getId() != newProduct.getId() || existingOrderItem.getOrder().getId() != order.getId();
                    if (productOrOrderChanged && orderItemRepository.existsByOrderAndProduct(order, newProduct)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "Product '" + newProduct.getName() + "' already exists in Order ID " + order.getId()));
                    }

                    // --- START REVISED STOCK LOGIC ---

                    Product oldProduct = existingOrderItem.getProduct();
                    int oldQty = existingOrderItem.getQuantity();
                    int newQty = orderItemDto.getQuantity();

                    // Temporarily detach the old product to avoid Hibernate managing it unexpectedly
                    // We'll reload it if needed

                    if (oldProduct.getId() != newProduct.getId()) {
                        // Product is changing

                        // 4a. Check stock of *new* product
                        if (newProduct.getStockQuantity() < newQty) {
                            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(Map.of("error", "Not enough stock for new product " + newProduct.getName() + ". Requested: " + newQty + ", Available: " + newProduct.getStockQuantity()));
                        }

                        // 4b. Add stock back to the old product (reload it first for fresh data)
                        Product reloadedOldProduct = productRepository.findById(oldProduct.getId())
                                .orElseThrow(() -> new EntityNotFoundException("Old product " + oldProduct.getId() + " not found during update"));
                        reloadedOldProduct.setStockQuantity(reloadedOldProduct.getStockQuantity() + oldQty);
                        productRepository.save(reloadedOldProduct); // Save immediately

                        // 4c. Subtract stock from new product
                        newProduct.setStockQuantity(newProduct.getStockQuantity() - newQty);
                        productRepository.save(newProduct); // Save immediately

                    } else {
                        // Product is the same, just adjust quantity difference
                        int quantityDifference = newQty - oldQty;

                        if (quantityDifference != 0) {
                            // Reload the product to ensure we have the latest stock count
                            Product currentProduct = productRepository.findById(newProduct.getId())
                                    .orElseThrow(() -> new EntityNotFoundException("Product " + newProduct.getId() + " not found during update"));

                            // Check if enough stock exists for the increase
                            if (quantityDifference > 0 && currentProduct.getStockQuantity() < quantityDifference) {
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(Map.of("error", "Not enough stock for " + currentProduct.getName() + ". Available: " + currentProduct.getStockQuantity() + ", Additional Requested: " + quantityDifference));
                            }

                            // Adjust stock by the difference
                            currentProduct.setStockQuantity(currentProduct.getStockQuantity() - quantityDifference);
                            productRepository.save(currentProduct); // Save immediately
                        }
                        // if quantityDifference == 0, no stock change needed
                    }
                    // --- END REVISED STOCK LOGIC ---

                    // 5. Update OrderItem fields
                    existingOrderItem.setOrder(order);
                    existingOrderItem.setProduct(newProduct);
                    existingOrderItem.setQuantity(newQty);
                    existingOrderItem.setUnitPrice(orderItemDto.getUnitPrice());

                    OrderItem updatedOrderItem = orderItemRepository.save(existingOrderItem);
                    return ResponseEntity.ok(orderItemMapper.toDto(updatedOrderItem));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @Transactional
    public ResponseEntity<?> deleteOrderItemById(int id) {
        return orderItemRepository.findById(id)
                .map(orderItem -> {
                    Product product = orderItem.getProduct();
                    product.setStockQuantity(product.getStockQuantity() + orderItem.getQuantity());
                    productRepository.save(product);

                    orderItemRepository.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<List<OrderItemDto>> getDeletedOrderItems() {
        var deletedItems = orderItemRepository.findAllDeleted()
                .stream()
                .map(orderItemMapper::toDto)
                .toList();
        return ResponseEntity.ok(deletedItems);
    }

    @Transactional
    public ResponseEntity<?> restoreOrderItem(int id) {
        return orderItemRepository.findTrulyById(id)
                .map(orderItem -> {
                    if (!orderItem.isDeleted()) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "OrderItem with id " + id + " is not deleted."));
                    }

                    Product product = orderItem.getProduct();
                    if (product.getStockQuantity() < orderItem.getQuantity()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Cannot restore item. Not enough stock for " + product.getName() + ". Required: " + orderItem.getQuantity() + ", Available: " + product.getStockQuantity()));
                    }

                    product.setStockQuantity(product.getStockQuantity() - orderItem.getQuantity());
                    productRepository.save(product);

                    orderItem.setDeleted(false);
                    OrderItem savedOrderItem = orderItemRepository.save(orderItem);
                    return ResponseEntity.ok(orderItemMapper.toDto(savedOrderItem));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}