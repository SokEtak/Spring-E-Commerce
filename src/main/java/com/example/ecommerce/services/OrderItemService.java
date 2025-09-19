package com.example.ecommerce.services;

import com.example.ecommerce.dtos.OrderItemDto;
import com.example.ecommerce.mappers.OrderItemMapper;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.models.OrderItem;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.repositories.OrderItemRepository;
import com.example.ecommerce.repositories.OrderRepository;
import com.example.ecommerce.repositories.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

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

    public ResponseEntity<OrderItemDto> addOrderItem(OrderItemDto orderItemDto) {
        // Validate orderId
        Order order = orderRepository.findById(orderItemDto.getOrderId())
                .orElse(null);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OrderItemDto("Order ID " + orderItemDto.getOrderId() + " does not exist"));
        }

        // Validate productId
        Product product = productRepository.findById(orderItemDto.getProductId())
                .orElse(null);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OrderItemDto("Product ID " + orderItemDto.getProductId() + " does not exist"));
        }

        OrderItem orderItem = orderItemMapper.toEntity(orderItemDto, order, product);
        OrderItem savedOrderItem = orderItemRepository.save(orderItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderItemMapper.toDto(savedOrderItem));
    }

    public ResponseEntity<OrderItemDto> getOrderItem(int id) {
        return orderItemRepository.findById(id)
                .map(orderItem -> ResponseEntity.ok(orderItemMapper.toDto(orderItem)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<OrderItemDto> updateOrderItem(int id, OrderItemDto orderItemDto) {
        return orderItemRepository.findById(id)
                .map(existingOrderItem -> {
                    // Validate orderId
                    Order order = orderRepository.findById(orderItemDto.getOrderId())
                            .orElse(null);
                    if (order == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new OrderItemDto("Order ID " + orderItemDto.getOrderId() + " does not exist"));
                    }

                    // Validate productId
                    Product product = productRepository.findById(orderItemDto.getProductId())
                            .orElse(null);
                    if (product == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new OrderItemDto("Product ID " + orderItemDto.getProductId() + " does not exist"));
                    }

                    OrderItem orderItem = orderItemMapper.toEntity(orderItemDto, order, product);
                    orderItem.setId(id);
                    OrderItem updatedOrderItem = orderItemRepository.save(orderItem);
                    return ResponseEntity.ok(orderItemMapper.toDto(updatedOrderItem));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteOrderItemById(int id) {
        if (!orderItemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderItemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}