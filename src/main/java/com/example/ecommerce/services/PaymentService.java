package com.example.ecommerce.services;

import com.example.ecommerce.dtos.PaymentDto;
import com.example.ecommerce.mappers.PaymentMapper;
import com.example.ecommerce.models.Order;
import com.example.ecommerce.models.Payment;
import com.example.ecommerce.models.PaymentMethod;
import com.example.ecommerce.repositories.OrderRepository;
import com.example.ecommerce.repositories.PaymentMethodRepository;
import com.example.ecommerce.repositories.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderRepository orderRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentService(PaymentRepository paymentRepository, PaymentMapper paymentMapper,
                          OrderRepository orderRepository, PaymentMethodRepository paymentMethodRepository) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.orderRepository = orderRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public ResponseEntity<List<PaymentDto>> getPayments(String sortBy, String direction) {
        if (!Set.of("id", "orderId", "paymentMethodId", "amount", "paymentDate", "status").contains(sortBy)) {
            sortBy = "id";
        }
        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = Sort.by(direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);

        List<PaymentDto> payments = paymentRepository.findAll(sort)
                .stream()
                .map(paymentMapper::toDto)
                .toList();
        return ResponseEntity.ok(payments);
    }

    public ResponseEntity<PaymentDto> addPayment(PaymentDto paymentDto) {
        // Validate orderId
        Order order = orderRepository.findById(paymentDto.getOrderId())
                .orElse(null);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PaymentDto("Order ID " + paymentDto.getOrderId() + " does not exist"));
        }

        // Validate paymentMethodId
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentDto.getPaymentMethodId())
                .orElse(null);
        if (paymentMethod == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PaymentDto("PaymentMethod ID " + paymentDto.getPaymentMethodId() + " does not exist"));
        }

        Payment payment = paymentMapper.toEntity(paymentDto, order, paymentMethod);
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now()); // e.g., 2025-09-07T15:25:00+07:00
        }
        logger.debug("Saving Payment entity: id={}, orderId={}, paymentMethodId={}",
                payment.getId(), order.getId(), paymentMethod.getId());
        Payment savedPayment = paymentRepository.save(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMapper.toDto(savedPayment));
    }

    public ResponseEntity<PaymentDto> getPayment(Integer id) {
        return paymentRepository.findById(id)
                .map(payment -> ResponseEntity.ok(paymentMapper.toDto(payment)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<PaymentDto> updatePayment(Integer id, PaymentDto paymentDto) {
        return paymentRepository.findById(id)
                .map(existingPayment -> {
                    // Validate orderId
                    Order order = orderRepository.findById(paymentDto.getOrderId())
                            .orElse(null);
                    if (order == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new PaymentDto("Order ID " + paymentDto.getOrderId() + " does not exist"));
                    }

                    // Validate paymentMethodId
                    PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentDto.getPaymentMethodId())
                            .orElse(null);
                    if (paymentMethod == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new PaymentDto("PaymentMethod ID " + paymentDto.getPaymentMethodId() + " does not exist"));
                    }

                    Payment payment = paymentMapper.toEntity(paymentDto, order, paymentMethod);
                    payment.setId(id);
                    logger.debug("Updating Payment entity: id={}", id);
                    Payment updatedPayment = paymentRepository.save(payment);
                    return ResponseEntity.ok(paymentMapper.toDto(updatedPayment));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<Void> deletePaymentById(Integer id) {
        if (!paymentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        paymentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}