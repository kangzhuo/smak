package com.smak.app.user;

import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.user.dto.UpdateProfileRequest;
import com.smak.app.user.dto.UpdateSettingsRequest;
import com.smak.app.user.dto.UserProfileResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));

        if (request.nickname() != null) {
            user.setNickname(request.nickname());
        }
        if (request.avatar() != null) {
            user.setAvatar(request.avatar());
        }
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        if (request.birthDate() != null) {
            user.setBirthDate(request.birthDate());
        }

        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserProfileResponse updateSettings(Long userId, UpdateSettingsRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));

        if (request.fontSizeMode() != null) {
            user.setFontSizeMode(request.fontSizeMode());
        }
        if (request.voiceEnabled() != null) {
            user.setVoiceEnabled(request.voiceEnabled());
        }
        if (request.darkMode() != null) {
            user.setDarkMode(request.darkMode());
        }

        return UserProfileResponse.from(userRepository.save(user));
    }
}
