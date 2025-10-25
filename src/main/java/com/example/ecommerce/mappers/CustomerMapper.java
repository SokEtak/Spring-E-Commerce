package com.example.ecommerce.mappers;

import com.example.ecommerce.dtos.CustomerDto;
import com.example.ecommerce.models.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerDto toDto(Customer customer) {
        if (customer == null) {
            return null;
        }
        // Updated to call the 7-argument constructor
        return new CustomerDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getFacebookName(),
                customer.getTelephone(),
                customer.getTelegram(),
                customer.getAddress()
                // 'customer.isDeleted()' argument removed
        );
    }

    public Customer toEntity(CustomerDto customerDto) {
        if (customerDto == null) {
            return null;
        }
        Customer customer = new Customer();
        customer.setId(customerDto.getId());
        customer.setFirstName(customerDto.getFirstName());
        customer.setLastName(customerDto.getLastName());
        customer.setFacebookName(customerDto.getFacebookName());
        customer.setTelephone(customerDto.getTelephone());
        customer.setTelegram(customerDto.getTelegram());
        customer.setAddress(customerDto.getAddress());
        return customer;
    }
}