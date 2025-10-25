package com.example.ecommerce.services;

import com.example.ecommerce.dtos.CategoryDto;
import com.example.ecommerce.mappers.CategoryMapper;
import com.example.ecommerce.models.Category;
import com.example.ecommerce.repositories.CategoryRepository;
import com.example.ecommerce.repositories.SubcategoryRepository; // Import the repository
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map; // Assuming this is still here from batch logic
import java.util.Set; // Assuming this is still here from batch logic

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final SubcategoryRepository subcategoryRepository; // Add this

    // Update the constructor
    public CategoryService(CategoryRepository categoryRepository,
                           CategoryMapper categoryMapper,
                           SubcategoryRepository subcategoryRepository) { // Add this
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.subcategoryRepository = subcategoryRepository; // Add this
    }

    // ... (getCategories, addCategory, addCategoriesBatch, getCategory, updateCategory methods are unchanged) ...

    public ResponseEntity<List<CategoryDto>> getCategories(String sortBy, String direction) {
        // ... (existing code)
        if (!Set.of("id", "name").contains(sortBy)) {
            sortBy = "id";
        }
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

    public ResponseEntity<?> addCategory(CategoryDto categoryDto) {
        // ... (existing code from our previous discussion)
        if (categoryRepository.findByName(categoryDto.getName()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("A category with the name '" + categoryDto.getName() + "' already exists.");
        }
        Category category = categoryMapper.toEntity(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryMapper.toDto(savedCategory));
    }

    @Transactional
    public ResponseEntity<?> addCategoriesBatch(List<CategoryDto> categoryDtos) {
        // ... (existing code from our previous discussion)
        // (This method returned ResponseEntity<?> so it's already compatible)
        var existingNames = categoryRepository.findByNameIn(
                categoryDtos.stream().map(CategoryDto::getName).toList()
        ).stream().map(Category::getName).toList();

        if (!existingNames.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("The following category names already exist: " + String.join(", ", existingNames));
        }
        var categories = categoryDtos.stream()
                .map(categoryMapper::toEntity)
                .toList();
        var savedCategories = categoryRepository.saveAll(categories);
        var savedCategoryDtos = savedCategories.stream()
                .map(categoryMapper::toDto)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategoryDtos);
    }

    public ResponseEntity<CategoryDto> getCategory(int id) {
        // ... (existing code)
        return categoryRepository.findById(id)
                .map(category -> ResponseEntity.ok(categoryMapper.toDto(category)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updateCategory(int id, CategoryDto categoryDto) {
        // ... (existing code from our previous discussion)
        // (This method returned ResponseEntity<?> so it's already compatible)
        return categoryRepository.findById(id)
                .map(existingCategory -> {
                    // Check for name conflict
                    if (categoryRepository.findByName(categoryDto.getName()).filter(cat -> cat.getId() != id).isPresent()) {
                        return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body("A category with the name '" + categoryDto.getName() + "' already exists.");
                    }
                    Category category = categoryMapper.toEntity(categoryDto);
                    category.setId(id);
                    Category updatedCategory = categoryRepository.save(category);
                    return ResponseEntity.ok(categoryMapper.toDto(updatedCategory));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- MODIFIED METHOD ---
    public ResponseEntity<?> deleteCategoryById(int id) {
        // 1. Find the category first
        return categoryRepository.findById(id)
                .map(category -> {
                    // 2. Check if it's being used by any subcategories
                    if (subcategoryRepository.existsByCategoryId(id)) {
                        // 3. If yes, return 409 CONFLICT with a helpful message
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Cannot delete category '" + category.getName() + "' because it is used by one or more subcategories.");
                    }

                    // 4. If no, proceed with deletion
                    categoryRepository.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                // 5. If category not found, return 404
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}