package com.example.ecommerce.controllers;

import com.example.ecommerce.dtos.PaymentDto;
import com.example.ecommerce.services.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentDto>> getPayments(
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return paymentService.getPayments(sortBy, direction);
    }

    @PostMapping
    public ResponseEntity<?> addPayment(@Valid @RequestBody PaymentDto paymentDto) {
        // The check for 'id != null' is removed.
        // @JsonProperty(READ_ONLY) in the DTO prevents 'id' from being deserialized.
        return paymentService.addPayment(paymentDto);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> addPaymentsBatch(@Valid @RequestBody List<PaymentDto> paymentDtos) {
        return paymentService.addPaymentsBatch(paymentDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Integer id) {
        return paymentService.getPayment(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePayment(@PathVariable Integer id, @Valid @RequestBody PaymentDto paymentDto) {
        return paymentService.updatePayment(id, paymentDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePaymentById(@PathVariable Integer id) {
        return paymentService.deletePaymentById(id);
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<?> restorePayment(@PathVariable Integer id) {
        return paymentService.restorePayment(id);
    }

    @GetMapping("/deleted")
    public ResponseEntity<List<PaymentDto>> getDeletedPayments() {
        return paymentService.getDeletedPayments();
    }
}