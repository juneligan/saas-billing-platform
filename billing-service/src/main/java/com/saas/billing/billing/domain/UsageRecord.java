package com.saas.billing.billing.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "usage_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "feature", nullable = false)
    private FeatureType feature;

    @Column(name = "period", nullable = false)
    private String period;  // yyyy-MM

    @Column(name = "total_usage", nullable = false)
    private Long totalUsage;

    @Column(name = "last_synced", nullable = false)
    private LocalDateTime lastSynced;
}