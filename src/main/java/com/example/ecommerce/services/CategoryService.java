package com.example.ecommerce.services;

import com.example.ecommerce.dtos.CategoryDto;
import com.example.ecommerce.mappers.CategoryMapper;
import com.example.ecommerce.models.Category;
import com.example.ecommerce.repositories.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public ResponseEntity<List<CategoryDto>> getCategories(String sortBy, String direction) {
        // Validate sortBy parameter
        if (!Set.of("id", "name").contains(sortBy)) {
            sortBy = "id";
        }
        // Validate direction parameter
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);

        var categories = categoryRepository.findAll(sort)
                .stream()
                .map(categoryMapper::toDto)
                .toList();
        return ResponseEntity.ok(categories);
    }

    public ResponseEntity<CategoryDto> addCategory(CategoryDto categoryDto) {
        Category category = categoryMapper.toEntity(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryMapper.toDto(savedCategory));
    }

    public ResponseEntity<CategoryDto> getCategory(int id) {
        return categoryRepository.findById(id)
                .map(category -> ResponseEntity.ok(categoryMapper.toDto(category)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<CategoryDto> updateCategory(int id, CategoryDto categoryDto) {
        return categoryRepository.findById(id)
                .map(existingCategory -> {
                    Category category = categoryMapper.toEntity(categoryDto);
                    category.setId(id);
                    Category updatedCategory = categoryRepository.save(category);
                    return ResponseEntity.ok(categoryMapper.toDto(updatedCategory));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteCategoryById(int id) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
