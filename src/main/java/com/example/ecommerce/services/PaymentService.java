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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*; // Import Set and Map
import java.util.stream.Collectors;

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
        // ... (unchanged)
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

    // --- MODIFIED: Added duplicate payment check ---
    public ResponseEntity<?> addPayment(PaymentDto paymentDto) {
        Order order = orderRepository.findById(paymentDto.getOrderId())
                .orElse(null);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Order ID " + paymentDto.getOrderId() + " does not exist"));
        }

        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentDto.getPaymentMethodId())
                .orElse(null);
        if (paymentMethod == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "PaymentMethod ID " + paymentDto.getPaymentMethodId() + " does not exist"));
        }

        // --- ADDED CHECK ---
        if (paymentRepository.existsByOrder_Id(paymentDto.getOrderId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "A payment already exists for Order ID " + paymentDto.getOrderId()));
        }
        // --- END CHECK ---

        Payment payment = paymentMapper.toEntity(paymentDto, order, paymentMethod);
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }
        logger.debug("Saving Payment entity: orderId={}, paymentMethodId={}",
                order.getId(), paymentMethod.getId());
        Payment savedPayment = paymentRepository.save(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMapper.toDto(savedPayment));
    }

    // --- MODIFIED: Corrected batch logic ---
    @Transactional
    public ResponseEntity<?> addPaymentsBatch(List<PaymentDto> paymentDtos) {
        List<PaymentDto> createdDtos = new ArrayList<>();
        List<Map<String, Object>> conflictingItems = new ArrayList<>();
        List<Payment> paymentsToSave = new ArrayList<>();

        // 1. Find all required parent entities
        Set<Integer> orderIds = paymentDtos.stream().map(PaymentDto::getOrderId).collect(Collectors.toSet());
        Set<Integer> paymentMethodIds = paymentDtos.stream().map(PaymentDto::getPaymentMethodId).collect(Collectors.toSet());

        Map<Integer, Order> orderMap = orderRepository.findAllById(orderIds).stream()
                .collect(Collectors.toMap(Order::getId, o -> o));
        Map<Integer, PaymentMethod> paymentMethodMap = paymentMethodRepository.findAllById(paymentMethodIds).stream()
                .collect(Collectors.toMap(PaymentMethod::getId, pm -> pm));

        // 2. Find orders that ALREADY have a payment in the DB
        Set<Integer> ordersWithExistingPayment = paymentRepository.findByOrder_IdIn(orderIds).stream()
                .map(p -> p.getOrder().getId())
                .collect(Collectors.toSet());

        // 3. Keep track of orders processed *in this batch*
        Set<Integer> ordersProcessedInBatch = new HashSet<>();

        // 4. Partition DTOs
        for (PaymentDto dto : paymentDtos) {
            Order order = orderMap.get(dto.getOrderId());
            PaymentMethod paymentMethod = paymentMethodMap.get(dto.getPaymentMethodId());
            String reason = null;

            if (order == null) {
                reason = "Order ID " + dto.getOrderId() + " does not exist";
            } else if (paymentMethod == null) {
                reason = "PaymentMethod ID " + dto.getPaymentMethodId() + " does not exist";
            } else if (ordersWithExistingPayment.contains(dto.getOrderId())) {
                reason = "A payment already exists for Order ID " + dto.getOrderId() + " in the database.";
            } else if (!ordersProcessedInBatch.add(dto.getOrderId())) {
                reason = "Duplicate payment for Order ID " + dto.getOrderId() + " in this batch.";
            }

            if (reason != null) {
                conflictingItems.add(Map.of("dto", dto, "reason", reason));
            } else {
                Payment payment = paymentMapper.toEntity(dto, order, paymentMethod);
                if (payment.getPaymentDate() == null) {
                    payment.setPaymentDate(LocalDateTime.now());
                }
                paymentsToSave.add(payment);
            }
        }

        // 5. Save all valid entities
        if (!paymentsToSave.isEmpty()) {
            var savedPayments = paymentRepository.saveAll(paymentsToSave);
            createdDtos = savedPayments.stream()
                    .map(paymentMapper::toDto)
                    .toList();
        }

        // 6. Build response (unchanged)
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

    public ResponseEntity<PaymentDto> getPayment(Integer id) {
        return paymentRepository.findById(id)
                .map(payment -> ResponseEntity.ok(paymentMapper.toDto(payment)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- MODIFIED: Added check for duplicate order on update ---
    public ResponseEntity<?> updatePayment(Integer id, PaymentDto paymentDto) {
        return paymentRepository.findById(id)
                .map(existingPayment -> {
                    Order order = orderRepository.findById(paymentDto.getOrderId())
                            .orElse(null);
                    if (order == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Order ID " + paymentDto.getOrderId() + " does not exist"));
                    }

                    PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentDto.getPaymentMethodId())
                            .orElse(null);
                    if (paymentMethod == null) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "PaymentMethod ID " + paymentDto.getPaymentMethodId() + " does not exist"));
                    }

                    // --- ADDED CHECK ---
                    // Check if the order ID is being changed, and if that new order ID already has a payment
                    if (existingPayment.getOrder().getId() != paymentDto.getOrderId() &&
                            paymentRepository.existsByOrder_Id(paymentDto.getOrderId())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "A payment already exists for the new Order ID " + paymentDto.getOrderId()));
                    }
                    // --- END CHECK ---

                    Payment payment = paymentMapper.toEntity(paymentDto, order, paymentMethod);
                    payment.setId(id);
                    logger.debug("Updating Payment entity: id={}", id);
                    Payment updatedPayment = paymentRepository.save(payment);
                    return ResponseEntity.ok(paymentMapper.toDto(updatedPayment));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public ResponseEntity<?> deletePaymentById(Integer id) {
        if (!paymentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        paymentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<List<PaymentDto>> getDeletedPayments() {
        var deletedPayments = paymentRepository.findAllDeleted()
                .stream()
                .map(paymentMapper::toDto)
                .toList();
        return ResponseEntity.ok(deletedPayments);
    }

    public ResponseEntity<?> restorePayment(Integer id) {
        return paymentRepository.findTrulyById(id)
                .map(payment -> {
                    if (!payment.isDeleted()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", "Payment with id " + id + " is not deleted."));
                    }

                    payment.setDeleted(false);
                    Payment savedPayment = paymentRepository.save(payment);
                    return ResponseEntity.ok(paymentMapper.toDto(savedPayment));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}