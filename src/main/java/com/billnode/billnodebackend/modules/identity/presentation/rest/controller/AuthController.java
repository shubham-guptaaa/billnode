package com.billnode.billnodebackend.modules.identity.presentation.rest.controller;

import com.billnode.billnodebackend.modules.identity.application.dto.LoginRequest;
import com.billnode.billnodebackend.modules.identity.application.dto.LoginResponse;
import com.billnode.billnodebackend.modules.identity.application.dto.RegisterRequest;
import com.billnode.billnodebackend.modules.identity.application.dto.RegisterResponse;
import com.billnode.billnodebackend.modules.identity.application.service.AuthenticationService;
import com.billnode.billnodebackend.modules.identity.application.service.RegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.billnode.billnodebackend.modules.identity.application.dto.CurrentUserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final AuthenticationService authenticationService;

    public AuthController(
            RegistrationService registrationService,
            AuthenticationService authenticationService
    ) {
        this.registrationService = registrationService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response =
                authenticationService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                authenticationService.getCurrentUser(jwt)
        );
    }
}