package com.smak.app.user.dto;

import com.smak.app.user.User;

import java.time.LocalDate;

public record UserProfileResponse(
        Long id,
        String phone,
        String nickname,
        String avatar,
        Integer gender,
        LocalDate birthDate,
        String fontSizeMode,
        Boolean voiceEnabled,
        Boolean darkMode
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getPhone(),
                user.getNickname(),
                user.getAvatar(),
                user.getGender(),
                user.getBirthDate(),
                user.getFontSizeMode(),
                user.getVoiceEnabled(),
                user.getDarkMode()
        );
    }
}
