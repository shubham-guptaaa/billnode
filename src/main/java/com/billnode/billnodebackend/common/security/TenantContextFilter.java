package com.billnode.billnodebackend.common.security;

import com.billnode.billnodebackend.common.tenant.TenantContext;
import com.billnode.billnodebackend.modules.tenant.application.service.TenantAuthorizationService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantContextFilter extends OncePerRequestFilter {

    private final TenantAuthorizationService authorizationService;

    public TenantContextFilter(
            TenantAuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return path.startsWith("/api/v1/auth/")
                || path.equals("/api/v1/tenants/my-businesses")
                || path.equals("/actuator/health");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)
                || !authentication.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }

        String tenantHeader = request.getHeader("X-Tenant-ID");

        if (tenantHeader == null || tenantHeader.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "X-Tenant-ID header is required"
            );
            return;
        }

        UUID tenantId;

        try {
            tenantId = UUID.fromString(tenantHeader);
        } catch (IllegalArgumentException exception) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid X-Tenant-ID"
            );
            return;
        }

        UUID userId = UUID.fromString(
                jwtAuth.getToken().getSubject()
        );

        if (!authorizationService.hasActiveMembership(userId, tenantId)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You do not have access to this business"
            );
            return;
        }

        try {
            TenantContext.setTenantId(tenantId);
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}