package com.example.ecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer id;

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

    @Size(max = 500, message = "remark must be less than 500 characters") // Optional validation
    private String remark;

    public PaymentDto() {
    }

    // Update constructor
    public PaymentDto(Integer id, Integer orderId, Integer paymentMethodId, BigDecimal amount,
                      LocalDateTime paymentDate, String status, String remark) { // Add remark
        this.id = id;
        this.orderId = orderId;
        this.paymentMethodId = paymentMethodId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
        this.remark = remark; // Add this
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
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}