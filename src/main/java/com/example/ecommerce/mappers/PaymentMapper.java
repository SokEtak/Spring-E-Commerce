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
                payment.getStatus(),
                payment.getRemark()
        );
    }

    public Payment toEntity(PaymentDto paymentDto, Order order, PaymentMethod paymentMethod) {
        if (paymentDto == null) {
            return null;
        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentDate(paymentDto.getPaymentDate());
        payment.setStatus(paymentDto.getStatus());
        payment.setRemark(paymentDto.getRemark());
        return payment;
    }
}