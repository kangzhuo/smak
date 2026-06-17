package com.smak.app.calc.dto;

import java.time.LocalDateTime;

public record CalcHistoryResponse(
    Long id,
    String calcType,
    String summary,
    Integer score,
    LocalDateTime createdAt,
    boolean favorite
) {
}
