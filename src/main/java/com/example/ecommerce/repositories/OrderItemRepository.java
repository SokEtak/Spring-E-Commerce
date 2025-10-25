package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Order; // Import
import com.example.ecommerce.models.OrderItem;
import com.example.ecommerce.models.Product; // Import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Import
import org.springframework.data.repository.query.Param; // Import

import java.util.List; // Import
import java.util.Optional; // Import

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

    // For duplicate check on create
    boolean existsByOrderAndProduct(Order order, Product product);

    // For duplicate check on update
    boolean existsByOrderAndProductAndIdNot(Order order, Product product, int id);

    @Query(value = "SELECT * FROM order_item WHERE id = :id", nativeQuery = true)
    Optional<OrderItem> findTrulyById(@Param("id") int id);

    @Query(value = "SELECT * FROM order_item WHERE is_deleted = true", nativeQuery = true)
    List<OrderItem> findAllDeleted();
}