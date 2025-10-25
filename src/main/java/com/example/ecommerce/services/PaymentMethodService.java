package com.example.ecommerce.services;

import com.example.ecommerce.dtos.PaymentMethodDto;
import com.example.ecommerce.mappers.PaymentMethodMapper;
import com.example.ecommerce.models.PaymentMethod;
import com.example.ecommerce.repositories.PaymentMethodRepository;
import com.example.ecommerce.repositories.PaymentRepository; // Import this
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;
    private final PaymentRepository paymentRepository;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository,
                                PaymentMethodMapper paymentMethodMapper,
                                PaymentRepository paymentRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentMethodMapper = paymentMethodMapper;
        this.paymentRepository = paymentRepository;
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

    public ResponseEntity<?> addPaymentMethod(PaymentMethodDto paymentMethodDto) {
        if (paymentMethodRepository.findByMethodType(paymentMethodDto.getMethodType()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Payment method type '" + paymentMethodDto.getMethodType() + "' already exists"));
        }
        PaymentMethod paymentMethod = paymentMethodMapper.toEntity(paymentMethodDto);
        PaymentMethod savedPaymentMethod = paymentMethodRepository.save(paymentMethod);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMethodMapper.toDto(savedPaymentMethod));
    }

    @Transactional
    public ResponseEntity<?> addPaymentMethodsBatch(List<PaymentMethodDto> paymentMethodDtos) {
        List<PaymentMethodDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<PaymentMethod> methodsToSave = new ArrayList<>();
        List<String> methodTypesInBatch = paymentMethodDtos.stream()
                .map(PaymentMethodDto::getMethodType)
                .toList();
        Set<String> existingMethodTypes = paymentMethodRepository.findByMethodTypeIn(methodTypesInBatch).stream()
                .map(PaymentMethod::getMethodType)
                .collect(Collectors.toSet());
        Set<String> processedMethodTypes = new HashSet<>();
        for (PaymentMethodDto dto : paymentMethodDtos) {
            String methodType = dto.getMethodType();
            String reason = null;
            if (existingMethodTypes.contains(methodType)) {
                reason = "Method type '" + methodType + "' already exists in DB.";
            } else if (!processedMethodTypes.add(methodType)) {
                reason = "Method type '" + methodType + "' is duplicated in this batch.";
            }
            if (reason != null) {
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
            } else {
                methodsToSave.add(paymentMethodMapper.toEntity(dto));
            }
        }
        if (!methodsToSave.isEmpty()) {
            var savedMethods = paymentMethodRepository.saveAll(methodsToSave);
            createdDtos = savedMethods.stream()
                    .map(paymentMethodMapper::toDto)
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

    public ResponseEntity<PaymentMethodDto> getPaymentMethod(Integer id) {
        return paymentMethodRepository.findById(id)
                .map(paymentMethod -> ResponseEntity.ok(paymentMethodMapper.toDto(paymentMethod)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> updatePaymentMethod(Integer id, PaymentMethodDto paymentMethodDto) {
        return paymentMethodRepository.findById(id)
                .map(existingPaymentMethod -> {
                    if (paymentMethodRepository.existsByMethodTypeAndIdNot(paymentMethodDto.getMethodType(), id)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "Payment method type '" + paymentMethodDto.getMethodType() + "' already exists"));
                    }
                    PaymentMethod paymentMethod = paymentMethodMapper.toEntity(paymentMethodDto);
                    paymentMethod.setId(id);
                    PaymentMethod updatedPaymentMethod = paymentMethodRepository.save(paymentMethod);
                    return ResponseEntity.ok(paymentMethodMapper.toDto(updatedPaymentMethod));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    public ResponseEntity<?> deletePaymentMethodById(Integer id) {
        // 1. Find the method first (to get its name for the error)
        return paymentMethodRepository.findById(id)
                .map(paymentMethod -> {
                    // 2. Check if it's being used by any payments
                    if (paymentRepository.existsByPaymentMethodId(id)) {
                        // 3. If yes, return 409 CONFLICT
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Cannot delete method '" + paymentMethod.getMethodType() + "' because it is used by one or more payments."));
                    }

                    // 4. If no, proceed with hard delete
                    paymentMethodRepository.delete(paymentMethod);
                    return ResponseEntity.noContent().build();
                })
                // 5. If not found, return 404
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}