package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NameRequest(
    @NotBlank(message = "姓名不能为空")
    String name,

    @NotNull(message = "性别不能为空")
    Integer gender
) {
}
