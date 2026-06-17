package com.smak.app.calc.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BaziRequest(
    @NotNull(message = "出生日期不能为空")
    LocalDate birthDate,

    String birthTime,

    @NotNull(message = "性别不能为空")
    Integer gender
) {
}
