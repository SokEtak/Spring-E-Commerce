package com.example.ecommerce.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "order must not be null")
    @ManyToOne
    @JoinColumn(name = "order_id", referencedColumnName = "id", nullable = false)
    private Order order;

    @NotNull(message = "paymentMethod must not be null")
    @ManyToOne
    @JoinColumn(name = "payment_method_id", referencedColumnName = "id", nullable = false)
    private PaymentMethod paymentMethod;

    @NotNull(message = "amount must not be null")
    @DecimalMin(value = "0.0", message = "amount must be non-negative")
    private BigDecimal amount;

    @NotNull(message = "paymentDate must not be null")
    private LocalDateTime paymentDate;

    @NotBlank(message = "status must not be blank")
    @Size(max = 50, message = "status must be less than 50 characters")
    @Pattern(regexp = "^(PENDING|COMPLETED|FAILED)$", message = "status must be one of: PENDING, COMPLETED, FAILED")
    private String status;

    public Payment() {
    }

    public Payment(Integer id, Order order, PaymentMethod paymentMethod, BigDecimal amount,
                   LocalDateTime paymentDate, String status) {
        this.id = id;
        this.order = order;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}