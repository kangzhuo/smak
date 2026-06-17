package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotBlank;

public record ConstellationRequest(
    @NotBlank(message = "星座不能为空")
    String constellation,

    String range
) {
}
