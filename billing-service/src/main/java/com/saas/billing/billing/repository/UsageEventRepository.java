package com.saas.billing.billing.repository;

import com.saas.billing.billing.domain.UsageEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;

public interface UsageEventRepository extends JpaRepository<UsageEvent, Long> {
    List<UsageEvent> findByTenantIdOrderByRecordedAtDesc(UUID tenantId);
}