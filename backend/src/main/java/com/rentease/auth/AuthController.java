package com.rentease.auth;

import com.rentease.auth.dto.AuthResponse;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
import com.rentease.auth.dto.UserSummaryResponse;
import com.rentease.common.api.ApiResponse;
import com.rentease.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public registration/login endpoints and authenticated current-user endpoint.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> registerBusiness(
            @Valid @RequestBody RegisterBusinessRequest request
    ) {
        AuthResponse response = authService.registerBusiness(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Business registered successfully", response));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserSummaryResponse> me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return ApiResponse.ok(authService.getCurrentUser(principal));
    }
}
