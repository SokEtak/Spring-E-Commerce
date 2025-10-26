package com.example.ecommerce.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "orders")
@SQLDelete(sql = "UPDATE orders SET is_deleted = true WHERE id = ?")
@Where(clause = "is_deleted = false")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(name = "customer_id")
    private int customerId; // Still not a proper relationship

    @NotNull
    private LocalDateTime orderDate;

    @NotBlank
    @Size(max = 50)
    private String status;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal totalAmount;

    // --- ADD THIS ---
    @Column(length = 500) // Optional: Set a max length for the remark
    private String remark;
    // --- END ---

    @Column(nullable = false, columnDefinition = "boolean default false") // Added default for existing rows
    private boolean isDeleted = false;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Payment payment;

    public Order() {
    }

    // Update constructor if needed, or rely on setters
    public Order(int id, int customerId, LocalDateTime orderDate, String status, BigDecimal totalAmount, String remark) {
        this.id = id;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.remark = remark; // Add this
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}