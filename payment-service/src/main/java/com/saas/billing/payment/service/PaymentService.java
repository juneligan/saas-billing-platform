package com.saas.billing.payment.service;

import com.saas.billing.payment.domain.*;
import com.saas.billing.payment.event.*;
import com.saas.billing.payment.repository.*;
import com.saas.billing.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final MockPaymentProcessor processor;
    private final OverageCalculator overageCalculator;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    @Transactional
    public Invoice charge(UUID tenantId, String planName, BigDecimal baseAmount,
                          ChargeTrigger trigger, Map<String, Long> currentUsage,
                          Map<String, Long> planLimits) {

        String period = LocalDate.now().format(PERIOD_FORMAT);

        // 1. Calculate overage
        BigDecimal overageAmount = overageCalculator.calculate(currentUsage, planLimits);
        BigDecimal totalAmount = baseAmount.add(overageAmount);

        // 2. Create invoice
        Invoice invoice = Invoice.builder()
                .tenantId(tenantId)
                .planName(planName)
                .period(period)
                .baseAmount(baseAmount)
                .overageAmount(overageAmount)
                .totalAmount(totalAmount)
                .status(InvoiceStatus.PENDING)
                .triggerType(trigger)
                .createdAt(LocalDateTime.now())
                .build();
        invoice = invoiceRepository.save(invoice);

        // 3. Publish invoice.created
        kafkaTemplate.send("invoice.created", tenantId.toString(),
                InvoiceCreatedEvent.builder()
                        .invoiceId(invoice.getId())
                        .tenantId(tenantId)
                        .planName(planName)
                        .period(period)
                        .totalAmount(totalAmount)
                        .triggerType(trigger.name())
                        .createdAt(invoice.getCreatedAt().toInstant(java.time.ZoneOffset.UTC))
                        .build());

        // 4. Resolve payment method
        PaymentMethod method = paymentMethodRepository
                .findAllByTenantIdAndIsDefaultTrue(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No default payment method found for tenant: " + tenantId));

        // 5. Process charge
        MockPaymentProcessor.ProcessorResult result = processor.charge(tenantId, method.getFlagged());

        // 6. Persist transaction
        PaymentTransaction transaction = PaymentTransaction.builder()
                .invoiceId(invoice.getId())
                .tenantId(tenantId)
                .amount(totalAmount)
                .status(result.success() ? TransactionStatus.SUCCESS : TransactionStatus.FAILED)
                .failureReason(result.failureReason())
                .processorRef(result.processorRef())
                .attemptNumber(1)
                .createdAt(LocalDateTime.now())
                .build();
        transaction = transactionRepository.save(transaction);

        // 7. Update invoice status + publish outcome event
        if (result.success()) {
            invoice.setStatus(InvoiceStatus.PAID);
            invoice.setPaidAt(LocalDateTime.now());
            invoiceRepository.save(invoice);

            kafkaTemplate.send("payment.succeeded", tenantId.toString(),
                    PaymentSucceededEvent.builder()
                            .invoiceId(invoice.getId())
                            .transactionId(transaction.getId())
                            .tenantId(tenantId)
                            .planName(planName)
                            .amount(totalAmount)
                            .processorRef(result.processorRef())
                            .paidAt(invoice.getPaidAt().toInstant(java.time.ZoneOffset.UTC))
                            .build());
        } else {
            invoice.setStatus(InvoiceStatus.FAILED);
            invoiceRepository.save(invoice);

            kafkaTemplate.send("payment.failed", tenantId.toString(),
                    PaymentFailedEvent.builder()
                            .invoiceId(invoice.getId())
                            .transactionId(transaction.getId())
                            .tenantId(tenantId)
                            .amount(totalAmount)
                            .failureReason(result.failureReason())
                            .attemptNumber(1)
                            .failedAt(Instant.now())
                            .build());
        }

        log.info("Charge complete — tenant={} trigger={} amount={} status={}",
                tenantId, trigger, totalAmount, invoice.getStatus());
        return invoice;
    }

    @Transactional
    public Invoice refund(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));

        if (invoice.getStatus() != InvoiceStatus.PAID) {
            throw new IllegalStateException("Only PAID invoices can be refunded");
        }

        // Find the original successful transaction
        PaymentTransaction original = transactionRepository
                .findByInvoiceId(invoiceId).stream()
                .filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No successful transaction found for invoice: " + invoiceId));

        MockPaymentProcessor.ProcessorResult result = processor.refund(original.getProcessorRef());

        PaymentTransaction refundTx = PaymentTransaction.builder()
                .invoiceId(invoiceId)
                .tenantId(invoice.getTenantId())
                .amount(invoice.getTotalAmount().negate())
                .status(TransactionStatus.REFUNDED)
                .processorRef(result.processorRef())
                .attemptNumber(1)
                .createdAt(LocalDateTime.now())
                .build();
        refundTx = transactionRepository.save(refundTx);

        invoice.setStatus(InvoiceStatus.REFUNDED);
        invoiceRepository.save(invoice);

        kafkaTemplate.send("payment.refunded", invoice.getTenantId().toString(),
                PaymentRefundedEvent.builder()
                        .invoiceId(invoiceId)
                        .transactionId(refundTx.getId())
                        .tenantId(invoice.getTenantId())
                        .amount(invoice.getTotalAmount())
                        .reason("Manual refund")
                        .refundedAt(Instant.now())
                        .build());

        log.info("Refund complete — invoiceId={} tenant={}", invoiceId, invoice.getTenantId());
        return invoice;
    }

    public List<Invoice> getInvoiceHistory(UUID tenantId) {
        return invoiceRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    public List<PaymentTransaction> getTransactionHistory(UUID tenantId) {
        return transactionRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }
}