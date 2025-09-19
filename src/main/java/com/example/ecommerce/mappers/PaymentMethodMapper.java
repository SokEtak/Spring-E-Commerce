package com.example.ecommerce.mappers;

import com.example.ecommerce.dtos.PaymentMethodDto;
import com.example.ecommerce.models.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodMapper {

    public PaymentMethodDto toDto(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            return null;
        }
        return new PaymentMethodDto(
                paymentMethod.getId(),
                paymentMethod.getMethodType(),
                paymentMethod.getProvider(),
                paymentMethod.getDetails()
        );
    }

    public PaymentMethod toEntity(PaymentMethodDto paymentMethodDto) {
        if (paymentMethodDto == null) {
            return null;
        }
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setId(paymentMethodDto.getId());
        paymentMethod.setMethodType(paymentMethodDto.getMethodType());
        paymentMethod.setProvider(paymentMethodDto.getProvider());
        paymentMethod.setDetails(paymentMethodDto.getDetails());
        return paymentMethod;
    }
}