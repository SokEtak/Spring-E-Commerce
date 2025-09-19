package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Category;
import com.example.ecommerce.models.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Integer> {
    boolean existsByNameAndCategory(String name, Category category);
    boolean existsByNameAndCategoryAndIdNot(String name, Category category, Integer id);
}
