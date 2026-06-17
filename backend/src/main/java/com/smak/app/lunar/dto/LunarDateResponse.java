package com.smak.app.lunar.dto;

import java.time.LocalDate;
import java.util.List;

public record LunarDateResponse(
        LocalDate date,
        List<String> suitable,
        List<String> avoid,
        List<HourFortuneResponse> hours,
        String clashZodiac,
        String disclaimer
) {}
