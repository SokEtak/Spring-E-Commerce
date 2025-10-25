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
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
        // This sort logic is correct, it sorts by entity properties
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

    public ResponseEntity<?> addSubcategory(SubcategoryDto subcategoryDto) {
        Category category = categoryRepository.findById(subcategoryDto.getCategoryId())
                .orElse(null);
        if (category == null) {
            // This error must use ID, as we don't have the name
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error: Category not found with id: " + subcategoryDto.getCategoryId());
        }

        if (subcategoryRepository.existsByNameAndCategory(subcategoryDto.getName(), category)) {
            // MODIFIED: Return category name for better UX
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Subcategory name '" + subcategoryDto.getName() + "' already exists for category: '" + category.getName() + "'");
        }

        Subcategory subcategory = subcategoryMapper.toEntity(subcategoryDto);
        subcategory.setCategory(category);
        Subcategory savedSubcategory = subcategoryRepository.save(subcategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(subcategoryMapper.toDto(savedSubcategory));
    }

    @Transactional
    public ResponseEntity<?> addSubcategoriesBatch(List<SubcategoryDto> subcategoryDtos) {
        List<SubcategoryDto> createdDtos = new ArrayList<>();
        // MODIFIED: This is now a list of maps to hold the DTO and the reason
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Subcategory> subcategoriesToSave = new ArrayList<>();

        Set<Integer> categoryIds = subcategoryDtos.stream()
                .map(SubcategoryDto::getCategoryId)
                .collect(Collectors.toSet());
        Map<Integer, Category> categoryMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, category -> category));

        Set<String> processedKeys = new HashSet<>();

        for (SubcategoryDto dto : subcategoryDtos) {
            Category category = categoryMap.get(dto.getCategoryId());
            String reason; // To hold the conflict reason

            if (category == null) {
                // MODIFIED: Add reason to the conflict list
                reason = "Category not found with id: " + dto.getCategoryId();
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }

            if (subcategoryRepository.existsByNameAndCategory(dto.getName(), category)) {
                // MODIFIED: Add name-based reason
                reason = "Subcategory name '" + dto.getName() + "' already exists for category: '" + category.getName() + "'";
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }

            String uniqueKey = dto.getName() + ":" + category.getId();
            if (!processedKeys.add(uniqueKey)) {
                // MODIFIED: Add name-based reason for batch duplicate
                reason = "Duplicate entry in batch: '" + dto.getName() + "' for category: '" + category.getName() + "'";
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
                continue;
            }

            Subcategory subcategory = subcategoryMapper.toEntity(dto);
            subcategory.setCategory(category);
            subcategoriesToSave.add(subcategory);
        }

        if (!subcategoriesToSave.isEmpty()) {
            var savedSubcategories = subcategoryRepository.saveAll(subcategoriesToSave);
            createdDtos = savedSubcategories.stream()
                    .map(subcategoryMapper::toDto)
                    .toList();
        }

        // MODIFIED: The "conflicted" key now holds the list with reasons
        Map<String, Object> responseBody = Map.of(
                "created", createdDtos,
                "conflicted", conflictingItems
        );

        if (!createdDtos.isEmpty() && conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } else if (createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(responseBody);
        } else if (!createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(responseBody);
        } else {
            return ResponseEntity.ok(responseBody); // Empty request
        }
    }

    public ResponseEntity<SubcategoryDto> getSubcategory(int id) {
        return subcategoryRepository.findById(id)
                .map(subcategory -> ResponseEntity.ok(subcategoryMapper.toDto(subcategory)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updateSubcategory(int id, SubcategoryDto subcategoryDto) {
        return subcategoryRepository.findById(id)
                .map(existingSubcategory -> {
                    Category category = categoryRepository.findById(subcategoryDto.getCategoryId())
                            .orElse(null);
                    if (category == null) {
                        // This error must use ID
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body("Error: Category not found with id: " + subcategoryDto.getCategoryId());
                    }

                    if (subcategoryRepository.existsByNameAndCategoryAndIdNot(subcategoryDto.getName(), category, id)) {
                        // MODIFIED: Return category name for better UX
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Error: Subcategory name '" + subcategoryDto.getName() + "' already exists for category: '" + category.getName() + "'");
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