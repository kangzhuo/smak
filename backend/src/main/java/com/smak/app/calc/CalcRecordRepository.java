package com.smak.app.calc;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CalcRecordRepository extends JpaRepository<CalcRecord, Long> {
    List<CalcRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<CalcRecord> findByIdAndUserId(Long id, Long userId);
}