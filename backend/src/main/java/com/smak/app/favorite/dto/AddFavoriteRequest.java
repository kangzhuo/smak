package com.smak.app.favorite.dto;

import jakarta.validation.constraints.NotNull;

public record AddFavoriteRequest(
    @NotNull(message = "recordId 不能为空")
    Long recordId
) {
}
