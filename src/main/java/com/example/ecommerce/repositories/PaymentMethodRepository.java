package com.example.ecommerce.repositories;

import com.example.ecommerce.models.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection; // Import this
import java.util.List; // Import this
import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Integer> {

    Optional<PaymentMethod> findByMethodType(String methodType);

    boolean existsByMethodTypeAndIdNot(String methodType, Integer id);

    List<PaymentMethod> findByMethodTypeIn(Collection<String> methodTypes);
}