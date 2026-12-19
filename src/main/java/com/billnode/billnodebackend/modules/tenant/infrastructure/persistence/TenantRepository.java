package com.billnode.billnodebackend.modules.tenant.infrastructure.persistence;

import com.billnode.billnodebackend.modules.tenant.domain.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByGstin(String gstin);

    boolean existsByGstin(String gstin);
}