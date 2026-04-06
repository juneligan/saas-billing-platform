package com.saas.billing.payment.service;

import com.saas.billing.payment.domain.ChargeTrigger;
import com.saas.billing.payment.domain.InvoiceStatus;
import com.saas.billing.payment.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecurringBillingScheduler {

    private final PaymentService paymentService;
    private final InvoiceRepository invoiceRepository;

    // Runs on the 1st of every month at 02:00 AM
    @Scheduled(cron = "0 0 2 1 * *")
    public void runMonthlyBilling() {
        log.info("RecurringBillingScheduler — starting monthly billing run");
        String period = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        // In Phase 6 this will pull from billing-service via REST/Kafka
        // For now we stub with known test tenants — replace with real lookup
        log.warn("RecurringBillingScheduler — tenant lookup stubbed, wire to billing-service in Phase 6");
    }

    // Manually triggered version for testing via REST
    public void runForTenant(UUID tenantId, String planName, BigDecimal baseAmount) {
        String period = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        // Idempotency check — don't double-charge same period
        // if refunded, should have a manual recharge from another method
        boolean alreadyCharged = invoiceRepository
                .findTop1ByTenantIdAndPeriodAndTriggerTypeAndStatusIn(
                        tenantId, period, ChargeTrigger.RECURRING, List.of(InvoiceStatus.PAID, InvoiceStatus.REFUNDED)
                )
                .isPresent();

        if (alreadyCharged) {
            log.info("RecurringBillingScheduler — tenant={} already billed for period={}", tenantId, period);
            return;
        }

        paymentService.charge(tenantId, planName, baseAmount,
                ChargeTrigger.RECURRING, Map.of(), Map.of());
    }
}