package com.example.ecommerce.mappers;

import com.example.ecommerce.dtos.SubcategoryDto;
import com.example.ecommerce.models.Subcategory;
import org.springframework.stereotype.Component;

@Component
public class SubcategoryMapper {

    public SubcategoryDto toDto(Subcategory subcategory) {
        if (subcategory == null) {
            return null;
        }
        // Updated to pass category ID instead of name.
        // We can safely call getCategory().getId() because the
        // @JoinColumn(nullable = false) in your Subcategory model
        // guarantees the category will not be null.
        return new SubcategoryDto(
                subcategory.getId(),
                subcategory.getName(),
                subcategory.getCategory().getId()
        );
    }

    public Subcategory toEntity(SubcategoryDto subcategoryDto) {
        if (subcategoryDto == null) {
            return null;
        }
        Subcategory subcategory = new Subcategory();
        subcategory.setId(subcategoryDto.getId());
        subcategory.setName(subcategoryDto.getName());
        // This is still correct: the service is responsible for
        // finding and setting the Category entity.
        return subcategory;
    }
}