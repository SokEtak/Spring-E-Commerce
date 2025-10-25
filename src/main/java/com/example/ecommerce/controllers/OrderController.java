package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.OrderDto;
import com.example.ecommerce.services.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> getOrders(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return orderService.getOrders(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<?> addOrder(@Valid @RequestBody OrderDto orderDto) {
        return orderService.addOrder(orderDto);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> addOrdersBatch(@Valid @RequestBody List<OrderDto> orderDtos) {
        return orderService.addOrdersBatch(orderDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable int id) {
        return orderService.getOrder(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable int id, @Valid @RequestBody OrderDto orderDto) {
        return orderService.updateOrder(id, orderDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrderById(@PathVariable int id) {
        return orderService.deleteOrderById(id);
    }

    @GetMapping("/deleted")
    public ResponseEntity<List<OrderDto>> getDeletedOrders() {
        return orderService.getDeletedOrders();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<?> restoreOrder(@PathVariable int id) {
        return orderService.restoreOrder(id);
    }
}