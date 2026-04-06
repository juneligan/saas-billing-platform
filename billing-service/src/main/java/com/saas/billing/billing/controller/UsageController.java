package com.saas.billing.billing.controller;

import com.saas.billing.billing.domain.FeatureType;
import com.saas.billing.billing.domain.UsageRecord;
import com.saas.billing.billing.dto.UsageResponse;
import com.saas.billing.billing.service.UsageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/usage")
@RequiredArgsConstructor
public class UsageController {

    private final UsageService usageService;

    @PostMapping("/{tenantId}")
    public ResponseEntity<UsageResponse> recordUsage(
            @PathVariable UUID tenantId,
            @RequestParam FeatureType feature,
            @Valid @RequestParam(defaultValue = "1") @Min(1) int quantity) {
        return ResponseEntity.ok(usageService.recordUsage(tenantId, feature, quantity));
    }

    @GetMapping("/{tenantId}/current")
    public ResponseEntity<UsageService.CurrentUsageResponse> getCurrentUsage(
            @PathVariable UUID tenantId) {
        return ResponseEntity.ok(usageService.getCurrentUsage(tenantId));
    }

    @GetMapping("/{tenantId}/history")
    public ResponseEntity<List<UsageRecord>> getUsageHistory(
            @PathVariable UUID tenantId) {
        return ResponseEntity.ok(usageService.getUsageHistory(tenantId));
    }
}