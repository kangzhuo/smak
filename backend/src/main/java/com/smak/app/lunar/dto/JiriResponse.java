package com.smak.app.lunar.dto;

import java.time.LocalDate;

public record JiriResponse(
        LocalDate date,
        String type,
        String reason
) {}
