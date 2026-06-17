package com.smak.app.user.dto;

import jakarta.validation.constraints.Pattern;

public record UpdateSettingsRequest(
        @Pattern(regexp = "small|standard|large", message = "字体大小模式必须是 small、standard 或 large")
        String fontSizeMode,
        Boolean voiceEnabled,
        Boolean darkMode
) {}
