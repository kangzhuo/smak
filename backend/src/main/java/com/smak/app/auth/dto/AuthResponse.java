package com.smak.app.auth.dto;

import com.smak.app.user.dto.UserProfileResponse;

public record AuthResponse(
        String token,
        UserProfileResponse user
) {}
