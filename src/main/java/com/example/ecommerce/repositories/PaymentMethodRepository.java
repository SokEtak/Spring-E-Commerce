package com.example.ecommerce.repositories;

import com.example.ecommerce.models.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Integer> {
    Optional<PaymentMethod> findByMethodType(String methodType); // Added missing method
}