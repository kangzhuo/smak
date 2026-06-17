package com.smak.app.user.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateProfileRequest(
        @Size(max = 50, message = "昵称长度不能超过50")
        String nickname,
        String avatar,
        Integer gender,
        LocalDate birthDate
) {}
