package com.example.ecommerce.services;

import com.example.ecommerce.dtos.SubcategoryDto;
import com.example.ecommerce.mappers.SubcategoryMapper;
import com.example.ecommerce.models.Category;
import com.example.ecommerce.models.Subcategory;
import com.example.ecommerce.repositories.CategoryRepository;
import com.example.ecommerce.repositories.SubcategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SubcategoryService {

    private final SubcategoryRepository subcategoryRepository;
    private final SubcategoryMapper subcategoryMapper;
    private final CategoryRepository categoryRepository;

    public SubcategoryService(SubcategoryRepository subcategoryRepository, SubcategoryMapper subcategoryMapper, CategoryRepository categoryRepository) {
        this.subcategoryRepository = subcategoryRepository;
        this.subcategoryMapper = subcategoryMapper;
        this.categoryRepository = categoryRepository;
    }

    public ResponseEntity<List<SubcategoryDto>> getSubcategories(String sortBy, String direction) {
        if (!Set.of("id", "name", "category.name").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);

        var subcategories = subcategoryRepository.findAll(sort)
                .stream()
                .map(subcategoryMapper::toDto)
                .toList();
        return ResponseEntity.ok(subcategories);
    }

    public ResponseEntity<SubcategoryDto> addSubcategory(SubcategoryDto subcategoryDto) {
        // Check if category exists
        Category category = categoryRepository.findByName(subcategoryDto.getCategoryName())
                .orElse(null);
        if (category == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SubcategoryDto(0, null, "Error: Category not found: " + subcategoryDto.getCategoryName()));
        }

        // Check for duplicate subcategory name within the same category
        if (subcategoryRepository.existsByNameAndCategory(subcategoryDto.getName(), category)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SubcategoryDto(0, null, "Error: Subcategory name '" + subcategoryDto.getName() + "' already exists for category '" + subcategoryDto.getCategoryName() + "'"));
        }

        Subcategory subcategory = subcategoryMapper.toEntity(subcategoryDto);
        subcategory.setCategory(category);
        Subcategory savedSubcategory = subcategoryRepository.save(subcategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(subcategoryMapper.toDto(savedSubcategory));
    }

    public ResponseEntity<SubcategoryDto> getSubcategory(int id) {
        return subcategoryRepository.findById(id)
                .map(subcategory -> ResponseEntity.ok(subcategoryMapper.toDto(subcategory)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<SubcategoryDto> updateSubcategory(int id, SubcategoryDto subcategoryDto) {
        return subcategoryRepository.findById(id)
                .map(existingSubcategory -> {
                    // Check if category exists
                    Category category = categoryRepository.findByName(subcategoryDto.getCategoryName())
                            .orElse(null);
                    if (category == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new SubcategoryDto(0, null, "Error: Category not found: " + subcategoryDto.getCategoryName()));
                    }

                    // Check for duplicate subcategory name within the same category (excluding current ID)
                    if (subcategoryRepository.existsByNameAndCategoryAndIdNot(subcategoryDto.getName(), category, id)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new SubcategoryDto(0, null, "Error: Subcategory name '" + subcategoryDto.getName() + "' already exists for category '" + subcategoryDto.getCategoryName() + "'"));
                    }

                    Subcategory subcategory = subcategoryMapper.toEntity(subcategoryDto);
                    subcategory.setId(id);
                    subcategory.setCategory(category);
                    Subcategory updatedSubcategory = subcategoryRepository.save(subcategory);
                    return ResponseEntity.ok(subcategoryMapper.toDto(updatedSubcategory));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteSubcategoryById(int id) {
        if (!subcategoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        subcategoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}