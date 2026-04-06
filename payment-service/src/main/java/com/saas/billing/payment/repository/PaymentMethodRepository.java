package com.saas.billing.payment.repository;

import com.saas.billing.payment.domain.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    Optional<PaymentMethod> findAllByTenantIdAndIsDefaultTrue(UUID tenantId);
    boolean existsByTenantId(UUID tenantId);
}