package com.smak.app.user;

import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.security.CurrentUser;
import com.smak.app.user.dto.UpdateProfileRequest;
import com.smak.app.user.dto.UpdateSettingsRequest;
import com.smak.app.user.dto.UserProfileResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> getProfile(@CurrentUser Long userId) {
        return ApiResponse.success(userService.getProfile(userId));
    }

    @PutMapping("/profile")
    public ApiResponse<UserProfileResponse> updateProfile(@CurrentUser Long userId,
                                                          @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.success(userService.updateProfile(userId, request));
    }

    @PutMapping("/settings")
    public ApiResponse<UserProfileResponse> updateSettings(@CurrentUser Long userId,
                                                           @Valid @RequestBody UpdateSettingsRequest request) {
        return ApiResponse.success(userService.updateSettings(userId, request));
    }
}
