package com.smak.app.favorite;

import com.smak.app.calc.CalcRecord;
import com.smak.app.calc.CalcRecordRepository;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.favorite.dto.AddFavoriteRequest;
import com.smak.app.favorite.dto.FavoriteResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final CalcRecordRepository calcRecordRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            CalcRecordRepository calcRecordRepository
    ) {
        this.favoriteRepository = favoriteRepository;
        this.calcRecordRepository = calcRecordRepository;
    }

    @Transactional
    public FavoriteResponse add(Long userId, AddFavoriteRequest request) {
        // Check if record exists and belongs to user
        CalcRecord record = calcRecordRepository.findByIdAndUserId(request.recordId(), userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "记录不存在"));

        // Check if favorite already exists
        Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndCalcRecordId(userId, request.recordId());
        if (existingFavorite.isPresent()) {
            Favorite favorite = existingFavorite.get();
            return new FavoriteResponse(
                    favorite.getId(),
                    favorite.getCalcRecordId(),
                    favorite.getCalcType(),
                    record.getSummary(),
                    favorite.getCreatedAt()
            );
        }

        // Create new favorite
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setCalcRecordId(request.recordId());
        favorite.setCalcType(record.getCalcType());
        favorite = favoriteRepository.save(favorite);

        return new FavoriteResponse(
                favorite.getId(),
                favorite.getCalcRecordId(),
                favorite.getCalcType(),
                record.getSummary(),
                favorite.getCreatedAt()
        );
    }

    public List<FavoriteResponse> getFavorites(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return favorites.stream()
                .map(favorite -> {
                    // Get summary from associated CalcRecord
                    String summary = calcRecordRepository.findById(favorite.getCalcRecordId())
                            .map(CalcRecord::getSummary)
                            .orElse(null);
                    return new FavoriteResponse(
                            favorite.getId(),
                            favorite.getCalcRecordId(),
                            favorite.getCalcType(),
                            summary,
                            favorite.getCreatedAt()
                    );
                })
                .toList();
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "收藏不存在"));

        if (!favorite.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "收藏不存在");
        }

        favoriteRepository.delete(favorite);
    }

    @Transactional
    public void deleteByRecordId(Long userId, Long recordId) {
        Optional<Favorite> favoriteOpt = favoriteRepository.findByUserIdAndCalcRecordId(userId, recordId);
        favoriteOpt.ifPresent(favoriteRepository::delete);
    }
}
