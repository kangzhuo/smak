package com.smak.app.lunar.dto;

import java.time.LocalDate;

public record LunarMonthDayResponse(
        LocalDate date,
        String level,
        List<String> suitable,
        List<String> avoid
) {}
