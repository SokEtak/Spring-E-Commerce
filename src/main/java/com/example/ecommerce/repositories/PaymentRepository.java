package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection; // Import
import java.util.List; // Import
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    boolean existsByPaymentMethodId(Integer paymentMethodId);

    @Query(value = "SELECT * FROM payment WHERE id = :id", nativeQuery = true)
    Optional<Payment> findTrulyById(@Param("id") int id);

    @Query(value = "SELECT * FROM payment WHERE is_deleted = true", nativeQuery = true)
    List<Payment> findAllDeleted();

    boolean existsByOrder_Id(Integer orderId);

    List<Payment> findByOrder_IdIn(Collection<Integer> orderIds);
}