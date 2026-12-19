package com.billnode.billnodebackend.modules.tenant.infrastructure.persistence;

import com.billnode.billnodebackend.modules.tenant.domain.enums.MembershipStatus;
import com.billnode.billnodebackend.modules.tenant.domain.model.TenantMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantMembershipRepository
        extends JpaRepository<TenantMembership, UUID> {

    List<TenantMembership> findByUser_Id(UUID userId);

    List<TenantMembership> findByUser_IdAndStatus(
            UUID userId,
            MembershipStatus status
    );

    Optional<TenantMembership> findByTenant_IdAndUser_Id(
            UUID tenantId,
            UUID userId
    );

    boolean existsByTenant_IdAndUser_Id(
            UUID tenantId,
            UUID userId
    );
}