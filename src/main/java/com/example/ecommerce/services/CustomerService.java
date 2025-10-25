package com.example.ecommerce.services;

import com.example.ecommerce.dtos.CustomerDto;
import com.example.ecommerce.mappers.CustomerMapper;
import com.example.ecommerce.models.Customer;
import com.example.ecommerce.repositories.CustomerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public ResponseEntity<List<CustomerDto>> getCustomers(String sortBy, String direction) {
        // NOTE: This will now AUTOMATICALLY only find non-deleted customers
        if (!Set.of("id", "firstName", "lastName", "telephone").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }
        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        var customers = customerRepository.findAll(sort)
                .stream()
                .map(customerMapper::toDto)
                .toList();
        return ResponseEntity.ok(customers);
    }

    public ResponseEntity<List<CustomerDto>> getDeletedCustomers() {
        var deletedCustomers = customerRepository.findAllDeleted()
                .stream()
                .map(customerMapper::toDto)
                .toList();
        return ResponseEntity.ok(deletedCustomers);
    }

    public ResponseEntity<?> deleteCustomerById(int id) {
        // Thanks to @Where, existsById will return false if the customer
        // is already soft-deleted (or doesn't exist).
        if (!customerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Thanks to @SQLDelete, this will set is_deleted = true
        // instead of actually deleting the row.
        customerRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<?> restoreCustomer(int id) {
        // We use our custom query to find the customer even if they are soft-deleted
        return customerRepository.findTrulyById(id)
                .map(customer -> {
                    // Check if they are already restored
                    if (!customer.isDeleted()) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Error: Customer '" + customer.getFirstName() + "' is not deleted.");
                    }

                    // Restore the customer
                    customer.setDeleted(false);
                    Customer savedCustomer = customerRepository.save(customer);

                    // Return the restored customer
                    return ResponseEntity.ok(customerMapper.toDto(savedCustomer));
                })
                .orElseGet(() -> ResponseEntity.notFound().build()); // Customer truly doesn't exist
    }

    public ResponseEntity<?> addCustomer(CustomerDto customerDto) {
        // Check for duplicate telephone
        if (customerRepository.existsByTelephone(customerDto.getTelephone())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Telephone '" + customerDto.getTelephone() + "' already exists");
        }
        if (customerDto.getTelegram() != null && !customerDto.getTelegram().isEmpty() &&
                customerRepository.existsByTelegram(customerDto.getTelegram())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Telegram '" + customerDto.getTelegram() + "' already exists");
        }
        if (customerDto.getFacebookName() != null && !customerDto.getFacebookName().isEmpty() &&
                customerRepository.existsByFacebookName(customerDto.getFacebookName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error: Facebook Name '" + customerDto.getFacebookName() + "' already exists");
        }
        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerMapper.toDto(savedCustomer));
    }

    @Transactional
    public ResponseEntity<?> addCustomersBatch(List<CustomerDto> customerDtos) {
        List<CustomerDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Customer> customersToSave = new ArrayList<>();
        List<String> telephonesInBatch = customerDtos.stream()
                .map(CustomerDto::getTelephone)
                .toList();
        List<String> telegramsInBatch = customerDtos.stream()
                .map(CustomerDto::getTelegram)
                .filter(Objects::nonNull)
                .filter(s -> !s.isEmpty())
                .toList();
        List<String> facebookNamesInBatch = customerDtos.stream()
                .map(CustomerDto::getFacebookName)
                .filter(Objects::nonNull)
                .filter(s -> !s.isEmpty())
                .toList();
        Set<String> existingTelephones = customerRepository.findByTelephoneIn(telephonesInBatch).stream()
                .map(Customer::getTelephone)
                .collect(Collectors.toSet());
        Set<String> existingTelegrams = customerRepository.findByTelegramIn(telegramsInBatch).stream()
                .map(Customer::getTelegram)
                .collect(Collectors.toSet());
        Set<String> existingFacebookNames = customerRepository.findByFacebookNameIn(facebookNamesInBatch).stream()
                .map(Customer::getFacebookName)
                .collect(Collectors.toSet());
        Set<String> processedTelephones = new HashSet<>();
        Set<String> processedTelegrams = new HashSet<>();
        Set<String> processedFacebookNames = new HashSet<>();
        for (CustomerDto dto : customerDtos) {
            String telephone = dto.getTelephone();
            String telegram = dto.getTelegram();
            String facebookName = dto.getFacebookName();
            boolean hasTelegram = telegram != null && !telegram.isEmpty();
            boolean hasFacebookName = facebookName != null && !facebookName.isEmpty();
            String reason = null;
            if (existingTelephones.contains(telephone)) {
                reason = "Telephone '" + telephone + "' already exists in DB.";
            }
            else if (!processedTelephones.add(telephone)) {
                reason = "Telephone '" + telephone + "' is duplicated in this batch.";
            }
            else if (hasTelegram && existingTelegrams.contains(telegram)) {
                reason = "Telegram '" + telegram + "' already exists in DB.";
            }
            else if (hasTelegram && !processedTelegrams.add(telegram)) {
                reason = "Telegram '" + telegram + "' is duplicated in this batch.";
            }
            else if (hasFacebookName && existingFacebookNames.contains(facebookName)) {
                reason = "Facebook Name '" + facebookName + "' already exists in DB.";
            }
            else if (hasFacebookName && !processedFacebookNames.add(facebookName)) {
                reason = "Facebook Name '" + facebookName + "' is duplicated in this batch.";
            }
            if (reason != null) {
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
            } else {
                customersToSave.add(customerMapper.toEntity(dto));
            }
        }
        if (!customersToSave.isEmpty()) {
            var savedCustomers = customerRepository.saveAll(customersToSave);
            createdDtos = savedCustomers.stream()
                    .map(customerMapper::toDto)
                    .toList();
        }
        Map<String, Object> responseBody = Map.of(
                "created", createdDtos,
                "conflicted", conflictingItems
        );
        if (!createdDtos.isEmpty() && conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } else if (createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(responseBody);
        } else if (!createdDtos.isEmpty() && !conflictingItems.isEmpty()) {
            return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(responseBody);
        } else {
            return ResponseEntity.ok(responseBody);
        }
    }

    public ResponseEntity<CustomerDto> getCustomer(int id) {
        return customerRepository.findById(id)
                .map(customer -> ResponseEntity.ok(customerMapper.toDto(customer)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updateCustomer(int id, CustomerDto customerDto) {
        return customerRepository.findById(id)
                .map(existingCustomer -> {
                    if (customerRepository.existsByTelephoneAndIdNot(customerDto.getTelephone(), id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Error: Telephone '" + customerDto.getTelephone() + "' already exists");
                    }
                    if (customerDto.getTelegram() != null && !customerDto.getTelegram().isEmpty() &&
                            customerRepository.existsByTelegramAndIdNot(customerDto.getTelegram(), id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Error: Telegram '" + customerDto.getTelegram() + "' already exists");
                    }
                    if (customerDto.getFacebookName() != null && !customerDto.getFacebookName().isEmpty() &&
                            customerRepository.existsByFacebookNameAndIdNot(customerDto.getFacebookName(), id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body("Error: Facebook Name '" + customerDto.getFacebookName() + "' already exists");
                    }
                    Customer customer = customerMapper.toEntity(customerDto);
                    customer.setId(id);
                    Customer updatedCustomer = customerRepository.save(customer);
                    return ResponseEntity.ok(customerMapper.toDto(updatedCustomer));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}