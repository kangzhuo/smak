package com.smak.app.favorite.dto;

import java.time.LocalDateTime;

public record FavoriteResponse(
    Long id,
    Long recordId,
    String calcType,
    String summary,
    LocalDateTime createdAt
) {
}
