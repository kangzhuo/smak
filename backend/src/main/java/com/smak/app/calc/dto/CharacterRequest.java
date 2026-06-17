package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CharacterRequest(
    @NotBlank(message = "汉字不能为空")
    @Size(min = 1, max = 1, message = "请输入单个汉字")
    String character,

    String direction,

    String inputMethod
) {
}
