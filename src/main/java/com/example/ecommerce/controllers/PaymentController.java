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
    public ResponseEntity<PaymentDto> addPayment(@Valid @RequestBody PaymentDto paymentDto) {
        if (paymentDto.getId() != null) { // Valid comparison for Integer
            return ResponseEntity.badRequest().body(new PaymentDto("ID should not be provided for new payment"));
        }
        return paymentService.addPayment(paymentDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Integer id) {
        return paymentService.getPayment(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentDto> updatePayment(@PathVariable Integer id, @Valid @RequestBody PaymentDto paymentDto) {
        return paymentService.updatePayment(id, paymentDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentById(@PathVariable Integer id) {
        return paymentService.deletePaymentById(id);
    }
}