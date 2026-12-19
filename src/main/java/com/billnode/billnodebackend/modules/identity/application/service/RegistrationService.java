package com.billnode.billnodebackend.modules.identity.application.service;

import com.billnode.billnodebackend.modules.identity.application.dto.RegisterRequest;
import com.billnode.billnodebackend.modules.identity.application.dto.RegisterResponse;
import com.billnode.billnodebackend.modules.identity.domain.enums.UserStatus;
import com.billnode.billnodebackend.modules.identity.domain.model.User;
import com.billnode.billnodebackend.modules.identity.infrastructure.persistence.UserRepository;
import com.billnode.billnodebackend.modules.tenant.domain.enums.MembershipRole;
import com.billnode.billnodebackend.modules.tenant.domain.enums.MembershipStatus;
import com.billnode.billnodebackend.modules.tenant.domain.enums.TenantStatus;
import com.billnode.billnodebackend.modules.tenant.domain.model.Tenant;
import com.billnode.billnodebackend.modules.tenant.domain.model.TenantMembership;
import com.billnode.billnodebackend.modules.tenant.infrastructure.persistence.TenantMembershipRepository;
import com.billnode.billnodebackend.modules.tenant.infrastructure.persistence.TenantRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final TenantMembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            TenantMembershipRepository membershipRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        String gstin = request.gstin() == null
                || request.gstin().isBlank()
                ? null
                : request.gstin().trim().toUpperCase(Locale.ROOT);

        if (gstin != null && tenantRepository.existsByGstin(gstin)) {
            throw new IllegalArgumentException(
                    "GSTIN is already registered"
            );
        }

        // 1. Create user
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        user.setPhone(request.businessPhone());
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        // 2. Create business
        Tenant tenant = new Tenant();
        tenant.setBusinessName(request.businessName().trim());
        tenant.setBusinessEmail(request.businessEmail());
        tenant.setBusinessPhone(request.businessPhone());
        tenant.setGstin(gstin);
        tenant.setBusinessType(request.businessType());
        tenant.setStatus(TenantStatus.ACTIVE);

        Tenant savedTenant = tenantRepository.save(tenant);

        // 3. Assign OWNER membership
        TenantMembership membership = new TenantMembership();
        membership.setUser(savedUser);
        membership.setTenant(savedTenant);
        membership.setRole(MembershipRole.OWNER);
        membership.setStatus(MembershipStatus.ACTIVE);

        membershipRepository.save(membership);

        return new RegisterResponse(
                savedUser.getId(),
                savedTenant.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedTenant.getBusinessName(),
                MembershipRole.OWNER.name(),
                "Registration successful"
        );
    }
}