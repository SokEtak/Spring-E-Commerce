package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.OrderItemDto;
import com.example.ecommerce.services.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping
    public ResponseEntity<List<OrderItemDto>> getOrderItems(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return orderItemService.getOrderItems(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<OrderItemDto> addOrderItem(@Valid @RequestBody OrderItemDto orderItemDto) {
        return orderItemService.addOrderItem(orderItemDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderItemDto> getOrderItemById(@PathVariable int id) {
        return orderItemService.getOrderItem(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderItemDto> updateOrderItem(@PathVariable int id, @Valid @RequestBody OrderItemDto orderItemDto) {
        return orderItemService.updateOrderItem(id, orderItemDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderItemById(@PathVariable int id) {
        return orderItemService.deleteOrderItemById(id);
    }
}