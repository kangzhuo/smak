package com.smak.app.lunar;

import com.smak.app.common.api.ApiResponse;
import com.smak.app.lunar.dto.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/lunar")
public class LunarController {

    private final LunarService lunarService;

    public LunarController(LunarService lunarService) {
        this.lunarService = lunarService;
    }

    @GetMapping("/today")
    public ApiResponse<LunarDateResponse> getToday() {
        LocalDate today = lunarService.getToday();
        return ApiResponse.success(lunarService.getDate(today));
    }

    @GetMapping("/date")
    public ApiResponse<LunarDateResponse> getDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponse.success(lunarService.getDate(date));
    }

    @GetMapping("/month")
    public ApiResponse<LunarMonthResponse> getMonth(
            @RequestParam("year") Integer year,
            @RequestParam("month") Integer month
    ) {
        return ApiResponse.success(lunarService.getMonth(year, month));
    }

    @GetMapping("/jiri")
    public ApiResponse<List<JiriResponse>> getJiri(
            @RequestParam("type") String type,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ApiResponse.success(lunarService.getJiri(type, startDate, endDate));
    }
}
