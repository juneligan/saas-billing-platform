package com.saas.billing.billing.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trials")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Trial {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false, unique = true)
    private UUID tenantId;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;                  // startsAt + 14 days

    @Column(name = "expired_notified")
    @Builder.Default
    private Boolean expiredNotified = false; // true once Kafka event fired

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}