package com.saas.billing.tenant.service;

import com.saas.billing.tenant.domain.Tenant;
import com.saas.billing.tenant.domain.User;
import com.saas.billing.tenant.domain.UserRole;
import com.saas.billing.tenant.dto.*;
import com.saas.billing.shared.exception.DuplicateResourceException;
import com.saas.billing.shared.exception.InvalidCredentialsException;
import com.saas.billing.shared.exception.TenantNotFoundException;
import com.saas.billing.tenant.repository.TenantRepository;
import com.saas.billing.tenant.repository.UserRepository;
import com.saas.billing.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository   userRepository;
    private final JwtService       jwtService;
    private final PasswordEncoder  passwordEncoder;

    @Transactional
    public AuthResponse register(RegisterTenantRequest req) {

        Optional<Tenant> existingTenant = tenantRepository.findBySlugOrEmailOrName(req.slug(), req.email(), req.name())
                .stream()
                .filter(existing -> existing.getSlug().equalsIgnoreCase(req.slug())
                        || existing.getEmail().equalsIgnoreCase(req.email())
                        || existing.getName().equalsIgnoreCase(req.name()))
                .findAny();
        if (existingTenant.isPresent()) {
            Tenant existing = existingTenant.get();
            if (existing.getSlug().equalsIgnoreCase(req.slug())) {
                throw new DuplicateResourceException("Tenant", "slug", req.slug());
            }
            if (existing.getEmail().equalsIgnoreCase(req.email())) {
                throw new DuplicateResourceException("Tenant", "email", req.email());
            }
            if (existing.getName().equalsIgnoreCase(req.name())) {
                throw new DuplicateResourceException("Tenant", "name", req.name());
            }
        }

        // Build tenant — schema name derived from slug (safe for PostgreSQL)
        Tenant tenant = Tenant.builder()
                .name(req.name())
                .slug(req.slug())
                .email(req.email())
                .schemaName("tenant_" + req.slug().replace("-", "_"))
                .build();
        tenant = tenantRepository.save(tenant);

        // Create the owner user
        User owner = User.builder()
                .tenant(tenant)
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .role(UserRole.OWNER)
                .build();
        userRepository.save(owner);

        String token = jwtService.generateToken(
                owner.getEmail(),
                tenant.getId(),
                owner.getRole().name()
        );

        return new AuthResponse(token, owner.getEmail(),
                tenant.getId(), tenant.getName(), owner.getRole().name());
    }

    public AuthResponse login(LoginRequest req, UUID tenantId) {
        User user = userRepository.findByEmailAndTenantId(req.email(), tenantId)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash()))
            throw new InvalidCredentialsException();

        Tenant tenant = user.getTenant();
        String token  = jwtService.generateToken(
                user.getEmail(), tenant.getId(), user.getRole().name());

        return new AuthResponse(token, user.getEmail(),
                tenant.getId(), tenant.getName(), user.getRole().name());
    }

    public TenantResponse getTenant(UUID tenantId) {
        Tenant t = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
        return new TenantResponse(t.getId(), t.getName(), t.getSlug(),
                t.getEmail(), t.getStatus(), t.getCreatedAt());
    }
}