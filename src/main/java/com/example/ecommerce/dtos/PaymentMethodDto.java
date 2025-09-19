package com.example.ecommerce.dtos;

import jakarta.validation.constraints.*;

public class PaymentMethodDto {
    private Integer id;

    @NotBlank(message = "methodType must not be blank")
    @Size(max = 50, message = "methodType must be less than 50 characters")
    private String methodType;

    @Size(max = 100, message = "provider must be less than 100 characters")
    private String provider;

    @Size(max = 255, message = "details must be less than 255 characters")
    private String details;

    private String error;

    public PaymentMethodDto() {
    }

    public PaymentMethodDto(Integer id, String methodType, String provider, String details) {
        this.id = id;
        this.methodType = methodType;
        this.provider = provider;
        this.details = details;
        this.error = null;
    }

    public PaymentMethodDto(String error) {
        this.id = null;
        this.methodType = null;
        this.provider = null;
        this.details = null;
        this.error = error;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getMethodType() { return methodType; }
    public void setMethodType(String methodType) { this.methodType = methodType; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}