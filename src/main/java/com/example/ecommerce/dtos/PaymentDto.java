package com.example.ecommerce.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDto {
    private Integer id; // Ensure this is Integer, not int

    @NotNull(message = "orderId must not be null")
    @Min(value = 1, message = "orderId must be a positive integer")
    private Integer orderId;

    @NotNull(message = "paymentMethodId must not be null")
    @Min(value = 1, message = "paymentMethodId must be a positive integer")
    private Integer paymentMethodId;

    @NotNull(message = "amount must not be null")
    @DecimalMin(value = "0.0", message = "amount must be non-negative")
    private BigDecimal amount;

    @NotNull(message = "paymentDate must not be null")
    private LocalDateTime paymentDate;

    @NotBlank(message = "status must not be blank")
    @Size(max = 50, message = "status must be less than 50 characters")
    @Pattern(regexp = "^(PENDING|COMPLETED|FAILED)$", message = "status must be one of: PENDING, COMPLETED, FAILED")
    private String status;

    private String error;

    public PaymentDto() {
    }

    public PaymentDto(Integer id, Integer orderId, Integer paymentMethodId, BigDecimal amount,
                      LocalDateTime paymentDate, String status) {
        this.id = id;
        this.orderId = orderId;
        this.paymentMethodId = paymentMethodId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
        this.error = null;
    }

    public PaymentDto(String error) {
        this.id = null;
        this.orderId = null;
        this.paymentMethodId = null;
        this.amount = null;
        this.paymentDate = null;
        this.status = null;
        this.error = error;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(Integer paymentMethodId) { this.paymentMethodId = paymentMethodId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}