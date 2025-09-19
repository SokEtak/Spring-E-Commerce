package com.example.ecommerce.services;

import com.example.ecommerce.dtos.CustomerDto;
import com.example.ecommerce.mappers.CustomerMapper;
import com.example.ecommerce.models.Customer;
import com.example.ecommerce.repositories.CustomerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public ResponseEntity<List<CustomerDto>> getCustomers(String sortBy, String direction) {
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

    public ResponseEntity<CustomerDto> addCustomer(CustomerDto customerDto) {
        // Check for duplicate telephone
        if (customerRepository.existsByTelephone(customerDto.getTelephone())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerDto(0, null, null, null, "Error: Telephone '" + customerDto.getTelephone() + "' already exists", null, null));
        }

        // Check for duplicate telegram if provided
        if (customerDto.getTelegram() != null && !customerDto.getTelegram().isEmpty() &&
                customerRepository.existsByTelegram(customerDto.getTelegram())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerDto(0, null, null, null, null, "Error: Telegram '" + customerDto.getTelegram() + "' already exists", null));
        }

        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerMapper.toDto(savedCustomer));
    }

    public ResponseEntity<CustomerDto> getCustomer(int id) {
        return customerRepository.findById(id)
                .map(customer -> ResponseEntity.ok(customerMapper.toDto(customer)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<CustomerDto> updateCustomer(int id, CustomerDto customerDto) {
        return customerRepository.findById(id)
                .map(existingCustomer -> {
                    if (customerRepository.existsByTelephoneAndIdNot(customerDto.getTelephone(), id)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new CustomerDto("Telephone '" + customerDto.getTelephone() + "' already exists"));
                    }
                    if (customerDto.getTelegram() != null && !customerDto.getTelegram().isEmpty() &&
                            customerRepository.existsByTelegramAndIdNot(customerDto.getTelegram(), id)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new CustomerDto("Telegram '" + customerDto.getTelegram() + "' already exists"));
                    }
                    Customer customer = customerMapper.toEntity(customerDto);
                    customer.setId(id);
                    Customer updatedCustomer = customerRepository.save(customer);
                    return ResponseEntity.ok(customerMapper.toDto(updatedCustomer));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deleteCustomerById(int id) {
        if (!customerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        customerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}