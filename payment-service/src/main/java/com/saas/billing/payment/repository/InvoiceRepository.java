package com.saas.billing.payment.repository;

import com.saas.billing.payment.domain.Invoice;
import com.saas.billing.payment.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<Invoice> findByStatus(InvoiceStatus status);
    Optional<Invoice> findByTenantIdAndPeriodAndTriggerType(
        UUID tenantId, String period,
        com.saas.billing.payment.domain.ChargeTrigger triggerType);
    Optional<Invoice> findTop1ByTenantIdAndPeriodAndTriggerTypeAndStatusIn(
        UUID tenantId, String period,
        com.saas.billing.payment.domain.ChargeTrigger triggerType, List<InvoiceStatus> status);
}