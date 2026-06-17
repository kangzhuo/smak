package com.smak.app.chat.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChatAnswerResponse(
    String answer,
    List<String> sources,
    List<String> relatedQuestions,
    LocalDateTime createdAt
) {
}
