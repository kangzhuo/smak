package com.smak.app.calc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smak.app.adapter.AiServiceAdapter;
import com.smak.app.calc.dto.*;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.favorite.FavoriteRepository;
import com.smak.app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CalcService {

    private final UserRepository userRepository;
    private final CalcRecordRepository calcRecordRepository;
    private final FavoriteRepository favoriteRepository;
    private final AiServiceAdapter aiServiceAdapter;
    private final ObjectMapper objectMapper;

    public CalcService(
            UserRepository userRepository,
            CalcRecordRepository calcRecordRepository,
            FavoriteRepository favoriteRepository,
            AiServiceAdapter aiServiceAdapter,
            ObjectMapper objectMapper
    ) {
        this.userRepository = userRepository;
        this.calcRecordRepository = calcRecordRepository;
        this.favoriteRepository = favoriteRepository;
        this.aiServiceAdapter = aiServiceAdapter;
        this.objectMapper = objectMapper;
    }

    public CalcService(
            UserRepository userRepository,
            CalcRecordRepository calcRecordRepository,
            AiServiceAdapter aiServiceAdapter
    ) {
        this(userRepository, calcRecordRepository, null, aiServiceAdapter, new ObjectMapper());
    }

    @Transactional
    public CalcResponse calculateBazi(Long userId, BaziRequest request) {
        return calculate(userId, "BAZI", request);
    }

    @Transactional
    public CalcResponse calculateConstellation(Long userId, ConstellationRequest request) {
        return calculate(userId, "CONSTELLATION", request);
    }

    @Transactional
    public CalcResponse calculateTarot(Long userId, TarotRequest request) {
        return calculate(userId, "TAROT", request);
    }

    @Transactional
    public CalcResponse calculateName(Long userId, NameRequest request) {
        return calculate(userId, "NAME", request);
    }

    @Transactional
    public CalcResponse calculateZodiac(Long userId, ZodiacRequest request) {
        return calculate(userId, "ZODIAC", request);
    }

    @Transactional
    public CalcResponse calculateCharacter(Long userId, CharacterRequest request) {
        return calculate(userId, "CHARACTER", request);
    }

    private CalcResponse calculate(Long userId, String calcType, Object request) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        // Call AI adapter
        CalcResultResponse result = aiServiceAdapter.generateCalculation(calcType, request);

        // Serialize to JSON
        String inputJson;
        String resultJson;
        try {
            inputJson = objectMapper.writeValueAsString(request);
            resultJson = objectMapper.writeValueAsString(result);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "数据处理失败");
        }

        // Save record
        CalcRecord record = new CalcRecord();
        record.setUserId(userId);
        record.setCalcType(calcType);
        record.setInputData(inputJson);
        record.setResultData(resultJson);
        record.setSummary(result.summary());
        record.setScore(result.score());
        record = calcRecordRepository.save(record);

        // Check if favorite
        boolean isFavorite = false;
        if (favoriteRepository != null) {
            isFavorite = favoriteRepository.existsByUserIdAndCalcRecordId(
                userId, record.getId()
            );
        }

        return new CalcResponse(record.getId(), calcType, result, isFavorite);
    }

    public List<CalcRecord> getHistory(Long userId) {
        return calcRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<CalcRecord> getRecord(Long userId, Long id) {
        return calcRecordRepository.findByIdAndUserId(id, userId);
    }
}
