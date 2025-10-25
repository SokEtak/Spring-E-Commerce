package com.example.ecommerce.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.hibernate.annotations.SQLDelete; // Import
import org.hibernate.annotations.Where; // Import

@Entity
@Table(name = "order_item", uniqueConstraints = {
        // Prevents the same product from being added to the same order twice
        @UniqueConstraint(columnNames = {"order_id", "product_id"})
})
@SQLDelete(sql = "UPDATE order_item SET is_deleted = true WHERE id = ?") // Intercepts delete
@Where(clause = "is_deleted = false") // Filters all finds
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull(message = "orderId must not be null")
    @ManyToOne(fetch = FetchType.LAZY) // Use FetchType.LAZY
    @JoinColumn(name = "order_id", referencedColumnName = "id", nullable = false)
    private Order order;

    @NotNull(message = "productId must not be null")
    @ManyToOne(fetch = FetchType.LAZY) // Use FetchType.LAZY
    @JoinColumn(name = "product_id", referencedColumnName = "id", nullable = false)
    private Product product;

    @NotNull(message = "quantity must not be null")
    @Min(value = 1, message = "quantity must be at least 1")
    private int quantity;

    @NotNull(message = "unitPrice must not be null")
    @DecimalMin(value = "0.0", message = "unitPrice must be non-negative")
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private boolean isDeleted = false;

    public OrderItem() {
    }

    public OrderItem(int id, Order order, Product product, int quantity, BigDecimal unitPrice) {
        this.id = id;
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}