package com.saas.billing.billing.repository;

import com.saas.billing.billing.domain.UsageRecord;
import com.saas.billing.billing.domain.FeatureType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsageRecordRepository extends JpaRepository<UsageRecord, Long> {
    List<UsageRecord> findByTenantIdOrderByPeriodDesc(UUID tenantId);
    Optional<UsageRecord> findByTenantIdAndFeatureAndPeriod(UUID tenantId, FeatureType feature, String period);
}