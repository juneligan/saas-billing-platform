package com.saas.billing.billing.repository;

import com.saas.billing.billing.domain.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanRepository extends JpaRepository<Plan, UUID> {
    Optional<Plan> findByNameIgnoreCase(String name);
    List<Plan> findAllByActiveTrue();
}