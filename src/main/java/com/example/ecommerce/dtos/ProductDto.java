package com.example.ecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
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

    @NotNull(message = "categoryId is required")
    @Min(value = 1, message = "categoryId must be a positive number")
    private Integer categoryId;

    @NotNull(message = "isActive must not be null")
    private Boolean isActive;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    // 'isDeleted' field removed

    private String error;

    public ProductDto() {
    }

    // Constructor updated to remove isDeleted
    public ProductDto(int id, String name, String description, BigDecimal price,
                      Integer stockQuantity, Integer categoryId, Boolean isActive,
                      LocalDateTime createdAt) { // 'isDeleted' removed
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.categoryId = categoryId;
        this.isActive = isActive;
        this.createdAt = createdAt;
        // 'this.isDeleted' assignment removed
    }

    // Error constructor updated
    public ProductDto(String error) {
        this.id = 0;
        this.name = null;
        this.description = null;
        this.price = null;
        this.stockQuantity = null;
        this.categoryId = null;
        this.isActive = null;
        this.createdAt = null;
        // 'this.isDeleted = null' removed
        this.error = error;
    }

    // --- Standard Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
}