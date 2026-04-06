package com.saas.billing.billing.dto;

import com.saas.billing.billing.domain.FeatureType;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsageResponse {
    private String tenantId;
    private FeatureType feature;
    private int quantityRecorded;
    private long newTotal;
    private long limit;
    private String period;
}