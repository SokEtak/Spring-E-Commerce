package com.example.ecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderItemDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int id;

    @NotNull(message = "orderId must not be null")
    @Min(value = 1, message = "orderId must be a positive integer")
    private Integer orderId;

    @NotNull(message = "productId must not be null")
    @Min(value = 1, message = "productId must be a positive integer")
    private Integer productId;

    @NotNull(message = "quantity must not be null")
    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "unitPrice must not be null")
    @DecimalMin(value = "0.0", message = "unitPrice must be non-negative")
    private BigDecimal unitPrice;

    // The 'error' field is no longer needed
    // private String error;

    public OrderItemDto() {
    }

    public OrderItemDto(int id, Integer orderId, Integer productId, Integer quantity, BigDecimal unitPrice) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        // this.error = null;
    }

    // The 'error' constructor is no longer needed
    /*
    public OrderItemDto(String error) {
        this.id = 0;
        this.orderId = null;
        this.productId = null;
        this.quantity = null;
        this.unitPrice = null;
        this.error = error;
    }
    */

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}