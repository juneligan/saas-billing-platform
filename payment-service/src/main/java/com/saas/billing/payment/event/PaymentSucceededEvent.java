package com.saas.billing.payment.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentSucceededEvent {
    private Long invoiceId;
    private Long transactionId;
    private UUID tenantId;
    private String planName;
    private BigDecimal amount;
    private String processorRef;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private Instant paidAt;
}