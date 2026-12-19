package com.billnode.billnodebackend.modules.tenant.application.service;

import com.billnode.billnodebackend.modules.tenant.domain.enums.MembershipStatus;
import com.billnode.billnodebackend.modules.tenant.domain.enums.TenantStatus;
import com.billnode.billnodebackend.modules.tenant.infrastructure.persistence.TenantMembershipRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TenantAuthorizationService {

    private final TenantMembershipRepository membershipRepository;

    public TenantAuthorizationService(
            TenantMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public boolean hasActiveMembership(UUID userId, UUID tenantId) {

        return membershipRepository
                .findByTenant_IdAndUser_Id(tenantId, userId)
                .filter(membership ->
                        membership.getStatus() == MembershipStatus.ACTIVE
                )
                .filter(membership ->
                        membership.getTenant().getStatus() == TenantStatus.ACTIVE
                )
                .isPresent();
    }
}