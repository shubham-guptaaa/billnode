package com.billnode.billnodebackend.modules.tenant.application.service;

import com.billnode.billnodebackend.modules.tenant.application.dto.MyBusinessResponse;
import com.billnode.billnodebackend.modules.tenant.domain.enums.MembershipStatus;
import com.billnode.billnodebackend.modules.tenant.domain.enums.TenantStatus;
import com.billnode.billnodebackend.modules.tenant.infrastructure.persistence.TenantMembershipRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TenantService {

    private final TenantMembershipRepository membershipRepository;

    public TenantService(TenantMembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public List<MyBusinessResponse> getMyBusinesses(UUID userId) {

        return membershipRepository
                .findByUser_IdAndStatus(userId, MembershipStatus.ACTIVE)
                .stream()
                .filter(membership ->
                        membership.getTenant().getStatus() == TenantStatus.ACTIVE
                )
                .map(membership -> new MyBusinessResponse(
                        membership.getTenant().getId(),
                        membership.getTenant().getBusinessName(),
                        membership.getTenant().getGstin(),
                        membership.getRole().name()
                ))
                .toList();
    }
}