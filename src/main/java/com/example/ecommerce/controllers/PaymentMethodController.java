package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.PaymentMethodDto;
import com.example.ecommerce.services.PaymentMethodService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    public PaymentMethodController(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentMethodDto>> getPaymentMethods(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return paymentMethodService.getPaymentMethods(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<?> addPaymentMethod(@Valid @RequestBody PaymentMethodDto paymentMethodDto) {
        return paymentMethodService.addPaymentMethod(paymentMethodDto);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> addPaymentMethodsBatch(@Valid @RequestBody List<PaymentMethodDto> paymentMethodDtos) {
        return paymentMethodService.addPaymentMethodsBatch(paymentMethodDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentMethodDto> getPaymentMethodById(@PathVariable Integer id) {
        return paymentMethodService.getPaymentMethod(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePaymentMethod(@PathVariable Integer id,
                                                 @Valid @RequestBody PaymentMethodDto paymentMethodDto) {
        return paymentMethodService.updatePaymentMethod(id, paymentMethodDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePaymentMethodById(@PathVariable Integer id) {
        return paymentMethodService.deletePaymentMethodById(id);
    }
}