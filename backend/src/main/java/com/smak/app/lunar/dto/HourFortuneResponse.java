package com.smak.app.lunar.dto;

import java.util.List;

public record HourFortuneResponse(
        String timeRange,
        String zodiac,
        String level,
        List<String> suitable,
        List<String> avoid
) {}
