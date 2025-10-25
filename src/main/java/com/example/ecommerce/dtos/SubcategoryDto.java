package com.example.ecommerce.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SubcategoryDto {
    private int id;

    @NotBlank(message = "subcategory name must not be blank")
    @Size(max = 100, message = "subcategory name must be less than 100 characters")
    private String name;

    @NotNull(message = "categoryId is required")
    @Min(value = 1, message = "categoryId must be a positive number")
    private Integer categoryId;

    public SubcategoryDto() {
    }

    // This constructor will be used by the mapper for responses
    public SubcategoryDto(int id, String name, Integer categoryId) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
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

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
}