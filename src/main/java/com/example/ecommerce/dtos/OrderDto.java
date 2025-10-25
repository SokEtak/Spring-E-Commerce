package com.example.ecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int id;
    @NotNull(message = "customerId must not be null")
    @Min(value = 1, message = "customerId must be a positive integer")
    private Integer customerId;

    @NotNull(message = "orderDate must not be null")
    private LocalDateTime orderDate;

    @NotBlank(message = "status must not be blank")
    @Size(max = 50, message = "status must be less than 50 characters")
    @Pattern(regexp = "^(PENDING|PROCESSING|SHIPPED|DELIVERED|CANCELLED)$", message = "status must be one of: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED")
    private String status;

    @NotNull(message = "totalAmount must not be null")
    @DecimalMin(value = "0.0", message = "totalAmount must be non-negative")
    private BigDecimal totalAmount;

    private String error;

    public OrderDto() {
    }

    public OrderDto(int id, Integer customerId, LocalDateTime orderDate, String status, BigDecimal totalAmount) {
        this.id = id;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.error = null;
    }

    public OrderDto(String error) {
        this.id = 0;
        this.customerId = null;
        this.orderDate = null;
        this.status = null;
        this.totalAmount = null;
        this.error = error;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
