package com.example.ecommerce.services;

import com.example.ecommerce.dtos.OrderDto;
import com.example.ecommerce.mappers.OrderMapper;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.repositories.CustomerRepository;
import com.example.ecommerce.repositories.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.ArrayList;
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
        if (!Set.of("id", "customerId", "orderDate", "status", "totalAmount").contains(sortBy)) {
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
        // Validate customerId
        if (!customerRepository.existsById(orderDto.getCustomerId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: Customer ID " + orderDto.getCustomerId() + " does not exist");
        }

        Order order = orderMapper.toEntity(orderDto);
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toDto(savedOrder));
    }

    @Transactional
    public ResponseEntity<?> addOrdersBatch(List<OrderDto> orderDtos) {
        List<OrderDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Order> ordersToSave = new ArrayList<>();
        Set<Integer> customerIds = orderDtos.stream()
                .map(OrderDto::getCustomerId)
                .collect(Collectors.toSet());
        Set<Integer> existingCustomerIds = customerRepository.findAllById(customerIds).stream()
                .map(c -> c.getId())
                .collect(Collectors.toSet());
        for (OrderDto dto : orderDtos) {
            if (!existingCustomerIds.contains(dto.getCustomerId())) {
                String reason = "Customer ID " + dto.getCustomerId() + " does not exist";
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }
            Order order = orderMapper.toEntity(dto);
            ordersToSave.add(order);
        }
        if (!ordersToSave.isEmpty()) {
            var savedOrders = orderRepository.saveAll(ordersToSave);
            createdDtos = savedOrders.stream()
                    .map(orderMapper::toDto)
                    .toList();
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

    public ResponseEntity<OrderDto> getOrder(int id) {
        return orderRepository.findById(id)
                .map(order -> ResponseEntity.ok(orderMapper.toDto(order)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- MODIFIED: Return type and error body ---
    public ResponseEntity<?> updateOrder(int id, OrderDto orderDto) {
        return orderRepository.findById(id)
                .map(existingOrder -> {
                    // Validate customerId
                    if (!customerRepository.existsById(orderDto.getCustomerId())) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Error: Customer ID " + orderDto.getCustomerId() + " does not exist");
                    }

                    Order order = orderMapper.toEntity(orderDto);
                    order.setId(id);
                    Order updatedOrder = orderRepository.save(order);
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
                                .body("Error: Order with id " + id + " is not deleted.");
                    }

                    order.setDeleted(false);
                    Order savedOrder = orderRepository.save(order);
                    return ResponseEntity.ok(orderMapper.toDto(savedOrder));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}