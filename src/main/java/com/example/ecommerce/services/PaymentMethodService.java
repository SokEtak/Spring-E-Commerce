package com.example.ecommerce.services;

import com.example.ecommerce.dtos.PaymentMethodDto;
import com.example.ecommerce.mappers.PaymentMethodMapper;
import com.example.ecommerce.models.PaymentMethod;
import com.example.ecommerce.repositories.PaymentMethodRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository,
                                PaymentMethodMapper paymentMethodMapper) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentMethodMapper = paymentMethodMapper;
    }

    public ResponseEntity<List<PaymentMethodDto>> getPaymentMethods(String sortBy, String direction) {
        if (!Set.of("id", "methodType", "provider", "details").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);

        List<PaymentMethodDto> paymentMethods = paymentMethodRepository.findAll(sort)
                .stream()
                .map(paymentMethodMapper::toDto)
                .toList();
        return ResponseEntity.ok(paymentMethods);
    }

    public ResponseEntity<PaymentMethodDto> addPaymentMethod(PaymentMethodDto paymentMethodDto) {
        // Validate unique methodType
        if (paymentMethodRepository.findByMethodType(paymentMethodDto.getMethodType()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PaymentMethodDto("Payment method type " + paymentMethodDto.getMethodType() + " already exists"));
        }

        PaymentMethod paymentMethod = paymentMethodMapper.toEntity(paymentMethodDto);
        PaymentMethod savedPaymentMethod = paymentMethodRepository.save(paymentMethod);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMethodMapper.toDto(savedPaymentMethod));
    }

    public ResponseEntity<PaymentMethodDto> getPaymentMethod(Integer id) {
        return paymentMethodRepository.findById(id)
                .map(paymentMethod -> ResponseEntity.ok(paymentMethodMapper.toDto(paymentMethod)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<PaymentMethodDto> updatePaymentMethod(Integer id, PaymentMethodDto paymentMethodDto) {
        return paymentMethodRepository.findById(id)
                .map(existingPaymentMethod -> {
                    // Validate unique methodType (excluding current ID)
                    paymentMethodRepository.findByMethodType(paymentMethodDto.getMethodType())
                            .filter(pm -> !pm.getId().equals(id))
                            .ifPresent(pm -> {
                                throw new IllegalArgumentException("Payment method type " + paymentMethodDto.getMethodType() + " already exists");
                            });

                    PaymentMethod paymentMethod = paymentMethodMapper.toEntity(paymentMethodDto);
                    paymentMethod.setId(id);
                    PaymentMethod updatedPaymentMethod = paymentMethodRepository.save(paymentMethod);
                    return ResponseEntity.ok(paymentMethodMapper.toDto(updatedPaymentMethod));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deletePaymentMethodById(Integer id) {
        if (!paymentMethodRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        paymentMethodRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}