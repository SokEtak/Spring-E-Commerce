package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    boolean existsByTelephone(String telephone);
    boolean existsByTelephoneAndIdNot(String telephone, Integer id);
    boolean existsByTelegram(String telegram);
    boolean existsByTelegramAndIdNot(String telegram, Integer id);
}
