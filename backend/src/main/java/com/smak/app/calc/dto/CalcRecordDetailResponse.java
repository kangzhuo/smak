package com.smak.app.calc.dto;

import java.time.LocalDateTime;

public record CalcRecordDetailResponse(
    Long id,
    String calcType,
    Object inputData,
    CalcResultResponse result,
    LocalDateTime createdAt,
    boolean favorite
) {
}
