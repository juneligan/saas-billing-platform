package com.saas.billing.payment.controller;

import com.saas.billing.payment.domain.*;
import com.saas.billing.payment.repository.PaymentMethodRepository;
import com.saas.billing.payment.service.RecurringBillingScheduler;
import com.saas.billing.payment.service.PaymentService;
import com.saas.billing.shared.exception.DuplicateResourceException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final RecurringBillingScheduler recurringBillingScheduler;
    private final PaymentMethodRepository paymentMethodRepository;

    // Manual charge trigger
    @PostMapping("/{tenantId}/charge")
    public ResponseEntity<Invoice> charge(
            @PathVariable UUID tenantId,
            @RequestParam String planName,
            @RequestParam BigDecimal baseAmount) {
        Invoice invoice = paymentService.charge(
                tenantId, planName, baseAmount,
                ChargeTrigger.MANUAL, Map.of(), Map.of());
        return ResponseEntity.ok(invoice);
    }

    // Refund an invoice
    @PostMapping("/invoices/{invoiceId}/refund")
    public ResponseEntity<Invoice> refund(@PathVariable Long invoiceId) {
        return ResponseEntity.ok(paymentService.refund(invoiceId));
    }

    // Add payment method
    @PostMapping("/{tenantId}/methods")
    public ResponseEntity<PaymentMethod> addPaymentMethod(
            @PathVariable UUID tenantId,
            @Valid @RequestBody PaymentMethod method) {
        method.setTenantId(tenantId);
        method.setIsDefault(false);
        method.setFlagged(false);
        method.setCreatedAt(java.time.LocalDateTime.now());

        // 4. Resolve payment method
        Optional<PaymentMethod> paymentMethod = paymentMethodRepository
                .findAllByTenantIdAndIsDefaultTrue(tenantId)
                .filter(m -> m.getCardLastFour().equals(method.getCardLastFour())
                        && m.getCardBrand().equals(method.getCardBrand())
                        && m.getExpiryYear().equals(method.getExpiryYear())
                        && m.getExpiryMonth().equals(method.getExpiryMonth()));
        if (paymentMethod.isPresent()) {
            throw new DuplicateResourceException("Payment method", "cardLastFour", method.getCardLastFour());
        }
        return ResponseEntity.ok(
                paymentMethodRepository.save(method)
        );
    }

    // Invoice history
    @GetMapping("/{tenantId}/invoices")
    public ResponseEntity<List<Invoice>> getInvoices(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(paymentService.getInvoiceHistory(tenantId));
    }

    // Transaction history
    @GetMapping("/{tenantId}/transactions")
    public ResponseEntity<List<PaymentTransaction>> getTransactions(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(paymentService.getTransactionHistory(tenantId));
    }

    // Trigger recurring billing manually (for testing)
    @PostMapping("/{tenantId}/recurring")
    public ResponseEntity<Void> triggerRecurring(
            @PathVariable UUID tenantId,
            @RequestParam String planName,
            @RequestParam BigDecimal baseAmount) {
        recurringBillingScheduler.runForTenant(tenantId, planName, baseAmount);
        return ResponseEntity.ok().build();
    }
}