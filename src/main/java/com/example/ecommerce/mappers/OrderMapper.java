package com.example.ecommerce.mappers;

import com.example.ecommerce.dtos.OrderDto;
import com.example.ecommerce.models.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderDto toDto(Order order) {
        if (order == null) {
            return null;
        }
        return new OrderDto(
                order.getId(),
                order.getCustomerId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount()
        );
    }

    public Order toEntity(OrderDto orderDto) {
        if (orderDto == null) {
            return null;
        }
        Order order = new Order();
        order.setId(orderDto.getId());
        order.setCustomerId(orderDto.getCustomerId());
        order.setOrderDate(orderDto.getOrderDate());
        order.setStatus(orderDto.getStatus());
        order.setTotalAmount(orderDto.getTotalAmount());
        return order;
    }
}