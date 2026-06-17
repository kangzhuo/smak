package com.smak.app.calc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smak.app.calc.dto.*;
import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.common.security.CurrentUser;
import com.smak.app.favorite.FavoriteRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/calc")
public class CalcController {

    private final CalcService calcService;
    private final FavoriteRepository favoriteRepository;
    private final ObjectMapper objectMapper;

    public CalcController(
            CalcService calcService,
            FavoriteRepository favoriteRepository,
            ObjectMapper objectMapper
    ) {
        this.calcService = calcService;
        this.favoriteRepository = favoriteRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/bazi")
    public ApiResponse<CalcResponse> calculateBazi(
            @CurrentUser Long userId,
            @Valid @RequestBody BaziRequest request
    ) {
        return ApiResponse.success(calcService.calculateBazi(userId, request));
    }

    @PostMapping("/constellation")
    public ApiResponse<CalcResponse> calculateConstellation(
            @CurrentUser Long userId,
            @Valid @RequestBody ConstellationRequest request
    ) {
        return ApiResponse.success(calcService.calculateConstellation(userId, request));
    }

    @PostMapping("/tarot")
    public ApiResponse<CalcResponse> calculateTarot(
            @CurrentUser Long userId,
            @Valid @RequestBody TarotRequest request
    ) {
        return ApiResponse.success(calcService.calculateTarot(userId, request));
    }

    @PostMapping("/name")
    public ApiResponse<CalcResponse> calculateName(
            @CurrentUser Long userId,
            @Valid @RequestBody NameRequest request
    ) {
        return ApiResponse.success(calcService.calculateName(userId, request));
    }

    @PostMapping("/zodiac")
    public ApiResponse<CalcResponse> calculateZodiac(
            @CurrentUser Long userId,
            @Valid @RequestBody ZodiacRequest request
    ) {
        return ApiResponse.success(calcService.calculateZodiac(userId, request));
    }

    @PostMapping("/character")
    public ApiResponse<CalcResponse> calculateCharacter(
            @CurrentUser Long userId,
            @Valid @RequestBody CharacterRequest request
    ) {
        return ApiResponse.success(calcService.calculateCharacter(userId, request));
    }

    @GetMapping("/history")
    public ApiResponse<List<CalcHistoryResponse>> getHistory(@CurrentUser Long userId) {
        List<CalcRecord> records = calcService.getHistory(userId);
        List<CalcHistoryResponse> responses = records.stream().map(record -> {
            boolean isFavorite = false;
            if (favoriteRepository != null) {
                isFavorite = favoriteRepository.existsByUserIdAndCalcRecordId(
                    userId, record.getId()
                );
            }
            return new CalcHistoryResponse(
                record.getId(),
                record.getCalcType(),
                record.getSummary(),
                record.getScore(),
                record.getCreatedAt(),
                isFavorite
            );
        }).toList();
        return ApiResponse.success(responses);
    }

    @GetMapping("/records/{id}")
    public ApiResponse<CalcRecordDetailResponse> getRecord(
            @CurrentUser Long userId,
            @PathVariable Long id
    ) {
        CalcRecord record = calcService.getRecord(userId, id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "记录不存在"));

        try {
            Object input = objectMapper.readValue(record.getInputData(), Object.class);
            CalcResultResponse result = objectMapper.readValue(
                record.getResultData(), CalcResultResponse.class
            );
            boolean isFavorite = false;
            if (favoriteRepository != null) {
                isFavorite = favoriteRepository.existsByUserIdAndCalcRecordId(
                    userId, record.getId()
                );
            }
            return ApiResponse.success(new CalcRecordDetailResponse(
                record.getId(),
                record.getCalcType(),
                input,
                result,
                record.getCreatedAt(),
                isFavorite
            ));
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "数据解析失败");
        }
    }
}
