package com.smak.app.calc.dto;

public record CalcResponse(
    Long recordId,
    String calcType,
    CalcResultResponse result,
    boolean favorite
) {
}
