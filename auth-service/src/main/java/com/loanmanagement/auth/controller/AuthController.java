package com.loanmanagement.auth.controller;

import com.loanmanagement.auth.dto.LoginRequest;
import com.loanmanagement.auth.dto.LoginResponse;
import com.loanmanagement.auth.dto.RefreshTokenRequest;
import com.loanmanagement.auth.dto.StepUpRequest;
import com.loanmanagement.auth.dto.StepUpResponse;
import com.loanmanagement.auth.service.AuthService;
import com.loanmanagement.common.dto.ApiResponse;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login, Refresh, Logout")
@SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification = "Spring dependency injection intentionally retains the managed authentication service.")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login with username and password")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }

    @PostMapping("/step-up")
    @Operation(summary = "Reauthenticate for a sensitive operation")
    public ResponseEntity<ApiResponse<StepUpResponse>> stepUp(
            @Valid @RequestBody StepUpRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                "Step-up authentication successful",
                authService.stepUp(request, authentication.getName())));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout - blacklist access token and revoke refresh token")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) RefreshTokenRequest request) {

        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        String refreshToken = request != null ? request.getRefreshToken() : null;
        authService.logout(accessToken, refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
    }
}
