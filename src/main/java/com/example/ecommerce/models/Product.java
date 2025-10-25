package com.example.ecommerce.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.SQLDelete; // Import
import org.hibernate.annotations.Where; // Import

@Entity
@Table(name = "product")
@SQLDelete(sql = "UPDATE product SET is_deleted = true WHERE id = ?") // Intercepts delete
@Where(clause = "is_deleted = false") // Filters all finds
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotNull(message = "isActive must not be null")
    private Boolean isActive = true;

    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean isDeleted = false;

    public Product() {
    }

    // Constructor updated to accept Category object
    public Product(int id, String name, String description, BigDecimal price,
                   Integer stockQuantity, Category category, Boolean isActive,
                   LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.isActive = isActive;
        this.createdAt = createdAt;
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
    public Boolean getActive() { return isActive; }
    public void setActive(Boolean active) { isActive = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}