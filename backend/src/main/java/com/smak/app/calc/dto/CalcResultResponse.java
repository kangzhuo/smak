package com.smak.app.calc.dto;

import java.util.List;

public record CalcResultResponse(
    String summary,
    Integer score,
    List<CalcSectionResponse> sections,
    List<String> suggestions,
    LuckyTipsResponse luckyTips,
    String disclaimer
) {
}
