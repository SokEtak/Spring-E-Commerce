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
        return new SubcategoryDto(
                subcategory.getId(),
                subcategory.getName(),
                subcategory.getCategory() != null ? subcategory.getCategory().getName() : null
        );
    }

    public Subcategory toEntity(SubcategoryDto subcategoryDto) {
        if (subcategoryDto == null) {
            return null;
        }
        Subcategory subcategory = new Subcategory();
        subcategory.setId(subcategoryDto.getId());
        subcategory.setName(subcategoryDto.getName());
        // Category must be set separately in the service layer due to categoryName
        return subcategory;
    }
}