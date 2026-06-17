package com.smak.app.lunar;

import com.smak.app.lunar.dto.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<LunarDateResponse> getToday() {
        LocalDate today = lunarService.getToday();
        return ResponseEntity.ok(lunarService.getDate(today));
    }

    @GetMapping("/date")
    public ResponseEntity<LunarDateResponse> getDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(lunarService.getDate(date));
    }

    @GetMapping("/month")
    public ResponseEntity<LunarMonthResponse> getMonth(
            @RequestParam("year") Integer year,
            @RequestParam("month") Integer month
    ) {
        return ResponseEntity.ok(lunarService.getMonth(year, month));
    }

    @GetMapping("/jiri")
    public ResponseEntity<List<JiriResponse>> getJiri(
            @RequestParam("type") String type,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(lunarService.getJiri(type, startDate, endDate));
    }
}
