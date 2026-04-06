package com.saas.billing.payment.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_methods")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "card_last_four", nullable = false)
    private String cardLastFour;

    @Column(name = "card_brand", nullable = false)
    private String cardBrand;

    @Column(name = "expiry_month", nullable = false)
    private Integer expiryMonth;

    @Column(name = "expiry_year", nullable = false)
    private Integer expiryYear;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault;

    @Column(name = "flagged", nullable = false)
    private Boolean flagged;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}