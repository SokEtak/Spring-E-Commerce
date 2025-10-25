package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Category;
import com.example.ecommerce.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Import
import org.springframework.data.repository.query.Param; // Import

import java.util.List; // Import
import java.util.Optional; // Import

public interface ProductRepository extends JpaRepository<Product, Integer> {

    boolean existsByNameAndCategory(String name, Category category);

    @Query(value = "SELECT * FROM product WHERE id = :id", nativeQuery = true)
    Optional<Product> findTrulyById(@Param("id") int id);

    @Query(value = "SELECT * FROM product WHERE is_deleted = true", nativeQuery = true)
    List<Product> findAllDeleted();

}