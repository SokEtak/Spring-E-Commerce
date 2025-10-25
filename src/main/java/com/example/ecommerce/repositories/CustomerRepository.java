package com.example.ecommerce.repositories;

import com.example.ecommerce.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Import
import org.springframework.data.repository.query.Param; // Import

import java.util.Collection;
import java.util.List;
import java.util.Optional; // Import

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // (Existing methods)
    boolean existsByTelephone(String telephone);
    boolean existsByTelegram(String telegram);
    boolean existsByTelephoneAndIdNot(String telephone, int id);
    boolean existsByTelegramAndIdNot(String telegram, int id);
    List<Customer> findByTelephoneIn(Collection<String> telephones);
    List<Customer> findByTelegramIn(Collection<String> telegrams);
    boolean existsByFacebookName(String facebookName);
    boolean existsByFacebookNameAndIdNot(String facebookName, int id);
    List<Customer> findByFacebookNameIn(Collection<String> facebookNames);

    @Query(value = "SELECT * FROM customer WHERE id = :id", nativeQuery = true)
    Optional<Customer> findTrulyById(@Param("id") int id);

    @Query(value = "SELECT * FROM customer WHERE is_deleted = true", nativeQuery = true)
    List<Customer> findAllDeleted();
}