package com.example.ecommerce.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "payment_method")
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "methodType must not be blank")
    @Size(max = 50, message = "methodType must be less than 50 characters")
    @Column(unique = true)
    private String methodType;

    @Size(max = 100, message = "provider must be less than 100 characters")
    private String provider;

    @Size(max = 255, message = "details must be less than 255 characters")
    private String details;

    public PaymentMethod() {
    }

    public PaymentMethod(Integer id, String methodType, String provider, String details) {
        this.id = id;
        this.methodType = methodType;
        this.provider = provider;
        this.details = details;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMethodType() {
        return methodType;
    }

    public void setMethodType(String methodType) {
        this.methodType = methodType;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}