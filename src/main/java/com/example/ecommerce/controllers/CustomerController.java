package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.CustomerDto;
import com.example.ecommerce.services.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerDto>> getCustomers(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return customerService.getCustomers(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<?> addCustomer(@Valid @RequestBody CustomerDto customerDto) {
        return customerService.addCustomer(customerDto);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> addCustomersBatch(@Valid @RequestBody List<CustomerDto> customerDtos) {
        return customerService.addCustomersBatch(customerDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable int id) {
        return customerService.getCustomer(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable int id, @Valid @RequestBody CustomerDto customerDto) {
        return customerService.updateCustomer(id, customerDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomerById(@PathVariable int id) {
        return customerService.deleteCustomerById(id);
    }

    @GetMapping("/deleted")
    public ResponseEntity<List<CustomerDto>> getDeletedCustomers() {
        return customerService.getDeletedCustomers();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<?> restoreCustomer(@PathVariable int id) {
        return customerService.restoreCustomer(id);
    }
}