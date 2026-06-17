package com.smak.app.favorite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndCalcRecordId(Long userId, Long calcRecordId);
    boolean existsByUserIdAndCalcRecordId(Long userId, Long calcRecordId);
}