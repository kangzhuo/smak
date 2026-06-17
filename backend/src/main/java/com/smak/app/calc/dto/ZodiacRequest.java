package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotBlank;

public record ZodiacRequest(
    @NotBlank(message = "生肖不能为空")
    String zodiac,

    Integer birthYear,

    String range
) {
}
