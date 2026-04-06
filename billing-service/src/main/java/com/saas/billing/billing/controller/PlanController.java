package com.saas.billing.billing.controller;

import com.saas.billing.billing.dto.PlanResponse;
import com.saas.billing.billing.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // Public — no auth required (tenants need to see plans before signing up)
    @GetMapping("/plans")
    public ResponseEntity<List<PlanResponse>> getPlans() {
        return ResponseEntity.ok(planService.getAllActivePlans());
    }
}