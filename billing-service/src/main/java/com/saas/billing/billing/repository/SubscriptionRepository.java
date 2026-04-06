package com.saas.billing.billing.repository;

import com.saas.billing.billing.domain.Subscription;
import com.saas.billing.billing.domain.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.plan LEFT JOIN FETCH s.previousPlan WHERE s.tenantId = :tenantId")
    Optional<Subscription> findByTenantId(UUID tenantId);
    List<Subscription> findAllByStatus(SubscriptionStatus status);
}