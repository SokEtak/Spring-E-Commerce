package com.example.ecommerce.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductDto {
    private int id;

    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name must be less than 100 characters")
    private String name;

    @Size(max = 1000, message = "description must be less than 1000 characters")
    private String description;

    @NotNull(message = "price must not be null")
    @DecimalMin(value = "0.0", message = "price must be non-negative")
    private BigDecimal price;

    @NotNull(message = "stockQuantity must not be null")
    @Min(value = 0, message = "stockQuantity must be non-negative")
    private Integer stockQuantity;

    @Size(max = 50, message = "category must be less than 50 characters")
    private String category;

    @NotNull(message = "isActive must not be null")
    private Boolean isActive;

    private LocalDateTime createdAt;

    private String error;

    public ProductDto() {
    }

    public ProductDto(int id, String name, String description, BigDecimal price,
                      Integer stockQuantity, String category, Boolean isActive,
                      LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.isActive = isActive;
        this.createdAt = createdAt;
//        this.error = null;
    }

    public ProductDto(String error) {
        this.id = 0;
        this.name = null;
        this.description = null;
        this.price = null;
        this.stockQuantity = null;
        this.category = null;
        this.isActive = null;
        this.createdAt = null;
        this.error = error;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}