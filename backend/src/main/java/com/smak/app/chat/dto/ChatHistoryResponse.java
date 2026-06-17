package com.smak.app.chat.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChatHistoryResponse(
    Long id,
    String question,
    String answer,
    List<String> sources,
    List<String> relatedQuestions,
    LocalDateTime createdAt
) {
}
