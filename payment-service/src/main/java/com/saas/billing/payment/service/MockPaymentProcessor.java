package com.saas.billing.payment.service;

import com.saas.billing.payment.config.MockPaymentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MockPaymentProcessor {

    private final MockPaymentProperties properties;

    public record ProcessorResult(boolean success, String processorRef, String failureReason) {}

    public ProcessorResult charge(UUID tenantId, boolean cardFlagged) {
        if (cardFlagged) {
            log.warn("MockProcessor — card flagged for tenant={}", tenantId);
            return new ProcessorResult(false, null, "Card flagged — transaction declined");
        }

        boolean success = Math.random() < properties.getSuccessRate();
        if (success) {
            String ref = "mock-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("MockProcessor — charge SUCCESS tenant={} ref={}", tenantId, ref);
            return new ProcessorResult(true, ref, null);
        } else {
            log.warn("MockProcessor — charge FAILED tenant={}", tenantId);
            return new ProcessorResult(false, null, "Insufficient funds — simulated failure");
        }
    }

    public ProcessorResult refund(String originalRef) {
        String refundRef = "refund-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("MockProcessor — refund SUCCESS originalRef={} refundRef={}", originalRef, refundRef);
        return new ProcessorResult(true, refundRef, null);
    }
}