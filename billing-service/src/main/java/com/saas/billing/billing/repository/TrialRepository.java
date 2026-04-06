package com.saas.billing.billing.repository;

import com.saas.billing.billing.domain.Trial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrialRepository extends JpaRepository<Trial, UUID> {
    Optional<Trial> findByTenantId(UUID tenantId);

    // Finds all trials that have ended but haven't fired the Kafka event yet
    @Query("SELECT t FROM Trial t WHERE t.endsAt <= :now AND t.expiredNotified = false")
    List<Trial> findExpiredUnnotified(Instant now);
}