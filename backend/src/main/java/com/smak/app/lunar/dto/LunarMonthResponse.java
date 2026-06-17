package com.smak.app.lunar.dto;

import java.util.List;

public record LunarMonthResponse(
        Integer year,
        Integer month,
        List<LunarMonthDayResponse> days
) {}
