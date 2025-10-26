package com.example.ecommerce.services;

import com.example.ecommerce.dtos.OrderDto;
import com.example.ecommerce.mappers.OrderMapper;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.repositories.CustomerRepository; // You should ideally use Customer model, not just ID
import com.example.ecommerce.repositories.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime; // Import LocalDateTime if setting default date
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashSet; // Import HashSet for batch processing
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.customerRepository = customerRepository;
    }

    public ResponseEntity<List<OrderDto>> getOrders(String sortBy, String direction) {
        // Optionally add "remark" to the allowed sort fields
        if (!Set.of("id", "customerId", "orderDate", "status", "totalAmount", "remark").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }
        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        var orders = orderRepository.findAll(sort)
                .stream()
                .map(orderMapper::toDto)
                .toList();
        return ResponseEntity.ok(orders);
    }

    public ResponseEntity<?> addOrder(OrderDto orderDto) {
        // Validate customerId - Consider changing Order model to have a Customer relationship
        if (!customerRepository.existsById(orderDto.getCustomerId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Customer ID " + orderDto.getCustomerId() + " does not exist"));
        }

        Order order = orderMapper.toEntity(orderDto); // Mapper now sets remark
        // Optionally set default orderDate if not provided
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDateTime.now());
        }
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toDto(savedOrder));
    }

    @Transactional
    public ResponseEntity<?> addOrdersBatch(List<OrderDto> orderDtos) {
        List<OrderDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Order> ordersToSave = new ArrayList<>();

        // 1. Find all required customer IDs
        Set<Integer> customerIds = orderDtos.stream()
                .map(OrderDto::getCustomerId)
                .collect(Collectors.toSet());

        // Find all customers that actually exist
        Set<Integer> existingCustomerIds = customerRepository.findAllById(customerIds).stream()
                .map(c -> c.getId()) // Assuming Customer model has getId()
                .collect(Collectors.toSet());

        // 2. Partition DTOs
        for (OrderDto dto : orderDtos) {
            String reason = null;
            if (!existingCustomerIds.contains(dto.getCustomerId())) {
                reason = "Customer ID " + dto.getCustomerId() + " does not exist";
            }
            // No unique constraint to check for Order itself (usually)

            if (reason != null) {
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
            } else {
                Order order = orderMapper.toEntity(dto); // Mapper handles remark
                if (order.getOrderDate() == null) {
                    order.setOrderDate(LocalDateTime.now());
                }
                ordersToSave.add(order);
            }
        }

        // 3. Save all valid entities
        if (!ordersToSave.isEmpty()) {
            var savedOrders = orderRepository.saveAll(ordersToSave);
            createdDtos = savedOrders.stream()
                    .map(orderMapper::toDto)
                    .toList();
        }

        // 4. Build response
        Map<String, Object> responseBody = Map.of(
                "created", createdDtos,
                "conflicted", conflictingItems
        );
        // Determine response status based on outcome
        if (!createdDtos.isEmpty() && conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } else if (createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            // If only conflicts, maybe return 400 or 409 depending on your preference
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseBody);
        } else if (!createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(responseBody);
        } else {
            return ResponseEntity.ok(responseBody); // Empty request
        }
    }


    public ResponseEntity<OrderDto> getOrder(int id) {
        return orderRepository.findById(id)
                .map(order -> ResponseEntity.ok(orderMapper.toDto(order)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updateOrder(int id, OrderDto orderDto) {
        return orderRepository.findById(id)
                .map(existingOrder -> {
                    // Validate customerId
                    if (!customerRepository.existsById(orderDto.getCustomerId())) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Customer ID " + orderDto.getCustomerId() + " does not exist"));
                    }

                    // Update existing entity directly - preserves fields not in DTO (like isDeleted)
                    existingOrder.setCustomerId(orderDto.getCustomerId());
                    existingOrder.setOrderDate(orderDto.getOrderDate());
                    existingOrder.setStatus(orderDto.getStatus());
                    existingOrder.setTotalAmount(orderDto.getTotalAmount());
                    existingOrder.setRemark(orderDto.getRemark()); // Set the remark

                    Order updatedOrder = orderRepository.save(existingOrder);
                    return ResponseEntity.ok(orderMapper.toDto(updatedOrder));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> deleteOrderById(int id) {
        if (!orderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<List<OrderDto>> getDeletedOrders() {
        var deletedOrders = orderRepository.findAllDeleted()
                .stream()
                .map(orderMapper::toDto)
                .toList();
        return ResponseEntity.ok(deletedOrders);
    }

    public ResponseEntity<?> restoreOrder(int id) {
        return orderRepository.findTrulyById(id)
                .map(order -> {
                    if (!order.isDeleted()) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "Order with id " + id + " is not deleted."));
                    }
                    order.setDeleted(false);
                    Order savedOrder = orderRepository.save(order);
                    return ResponseEntity.ok(orderMapper.toDto(savedOrder));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}