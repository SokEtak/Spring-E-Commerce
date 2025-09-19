package com.example.ecommerce.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SubcategoryDto {
    private int id;

    @NotBlank(message = "subcategory name must not be blank")
    @Size(max = 100, message = "subcategory name must be less than 100 characters")
    private String name;

    @NotBlank(message = "category name must not be blank")
    @Size(max = 100, message = "category name must be less than 100 characters")
    private String categoryName;

    public SubcategoryDto() {
    }

    public SubcategoryDto(int id, String name, String categoryName) {
        this.id = id;
        this.name = name;
        this.categoryName = categoryName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}