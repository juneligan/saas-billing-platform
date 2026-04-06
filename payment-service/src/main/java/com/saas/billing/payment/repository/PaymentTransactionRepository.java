package com.saas.billing.payment.repository;

import com.saas.billing.payment.domain.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    List<PaymentTransaction> findByInvoiceId(Long invoiceId);
}