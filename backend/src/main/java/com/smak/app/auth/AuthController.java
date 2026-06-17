package com.smak.app.auth;

import com.smak.app.auth.dto.AuthResponse;
import com.smak.app.auth.dto.LoginRequest;
import com.smak.app.auth.dto.RegisterRequest;
import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.security.CurrentUser;
import com.smak.app.user.UserService;
import com.smak.app.user.dto.UserProfileResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Boolean> logout() {
        return ApiResponse.success(true);
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getCurrentUser(@CurrentUser Long userId) {
        return ApiResponse.success(userService.getProfile(userId));
    }
}
