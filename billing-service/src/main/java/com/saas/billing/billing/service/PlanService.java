package com.saas.billing.billing.service;

import com.saas.billing.billing.domain.Plan;
import com.saas.billing.billing.dto.PlanResponse;
import com.saas.billing.billing.repository.PlanRepository;
import com.saas.billing.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;

    @Cacheable(value = "plans", key = "#root.methodName")
    public List<PlanResponse> getAllActivePlans() {
        log.debug("Loading active plans from DB (not cached yet)");
        return planRepository.findAllByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Plan getPlanByName(String name) {
        return planRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Plan not found: " + name + ". Valid plans: FREE, PRO, ENTERPRISE"));
    }

    public Plan getPlanById(UUID id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + id));
    }

    public PlanResponse toResponse(Plan plan) {
        return new PlanResponse(
            plan.getId(), plan.getName(), plan.getMonthlyPrice(),
            plan.getMaxUsers(), plan.getMaxApiCallsPerMonth(), plan.getDescription()
        );
    }
}