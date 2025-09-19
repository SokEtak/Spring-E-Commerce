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

import java.util.List;
import java.util.Set;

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

    public ResponseEntity<OrderDto> addOrder(OrderDto orderDto) {
        // Validate customerId
        if (!customerRepository.existsById(orderDto.getCustomerId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OrderDto("Customer ID " + orderDto.getCustomerId() + " does not exist"));
        }

        Order order = orderMapper.toEntity(orderDto);
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toDto(savedOrder));
    }

    public ResponseEntity<OrderDto> getOrder(int id) {
        return orderRepository.findById(id)
                .map(order -> ResponseEntity.ok(orderMapper.toDto(order)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<OrderDto> updateOrder(int id, OrderDto orderDto) {
        return orderRepository.findById(id)
                .map(existingOrder -> {
                    // Validate customerId
                    if (!customerRepository.existsById(orderDto.getCustomerId())) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new OrderDto("Customer ID " + orderDto.getCustomerId() + " does not exist"));
                    }

                    Order order = orderMapper.toEntity(orderDto);
                    order.setId(id);
                    Order updatedOrder = orderRepository.save(order);
                    return ResponseEntity.ok(orderMapper.toDto(updatedOrder));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteOrderById(int id) {
        if (!orderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}