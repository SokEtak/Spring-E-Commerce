package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.SubcategoryDto;
import com.example.ecommerce.services.SubcategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/subcategories")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    public SubcategoryController(SubcategoryService subcategoryService) {
        this.subcategoryService = subcategoryService;
    }

    @GetMapping
    public ResponseEntity<List<SubcategoryDto>> getSubcategories(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return subcategoryService.getSubcategories(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<?> addSubcategory(@Valid @RequestBody SubcategoryDto subcategoryDto) {
        return subcategoryService.addSubcategory(subcategoryDto);
    }

    // Cloned from CategoryController
    @PostMapping("/batch")
    public ResponseEntity<?> addSubcategoriesBatch(@Valid @RequestBody List<SubcategoryDto> subcategoryDtos) {
        return subcategoryService.addSubcategoriesBatch(subcategoryDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubcategoryDto> getSubcategoryById(@PathVariable int id) {
        return subcategoryService.getSubcategory(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSubcategory(@PathVariable int id, @Valid @RequestBody SubcategoryDto subcategoryDto) {
        return subcategoryService.updateSubcategory(id, subcategoryDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubcategoryById(@PathVariable int id) {
        return subcategoryService.deleteSubcategoryById(id);
    }
}