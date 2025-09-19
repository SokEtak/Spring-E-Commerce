package com.example.ecommerce.mappers;

import com.example.ecommerce.dtos.PaymentDto;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.models.Payment;
import com.example.ecommerce.models.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentDto toDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentDto(
                payment.getId(),
                payment.getOrder() != null ? payment.getOrder().getId() : null,
                payment.getPaymentMethod() != null ? payment.getPaymentMethod().getId() : null,
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getStatus()
        );
    }

    public Payment toEntity(PaymentDto paymentDto, Order order, PaymentMethod paymentMethod) {
        if (paymentDto == null) {
            return null;
        }
        Payment payment = new Payment();
        // Safely handle id comparison
        if (paymentDto.getId() == null || (paymentDto.getId() != null && paymentDto.getId() == 0)) {
            payment.setId(null); // Reset to null for new entities
        } else {
            payment.setId(paymentDto.getId());
        }
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentDate(paymentDto.getPaymentDate());
        payment.setStatus(paymentDto.getStatus());
        return payment;
    }
}