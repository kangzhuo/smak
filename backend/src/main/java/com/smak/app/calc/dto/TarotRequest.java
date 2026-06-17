package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotBlank;

public record TarotRequest(
    @NotBlank(message = "问题不能为空")
    String question,

    String spread
) {
}
