package com.smak.app.favorite;

import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.security.CurrentUser;
import com.smak.app.favorite.dto.AddFavoriteRequest;
import com.smak.app.favorite.dto.FavoriteResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ApiResponse<List<FavoriteResponse>> getFavorites(@CurrentUser Long userId) {
        return ApiResponse.success(favoriteService.getFavorites(userId));
    }

    @PostMapping
    public ApiResponse<FavoriteResponse> addFavorite(
            @CurrentUser Long userId,
            @Valid @RequestBody AddFavoriteRequest request
    ) {
        return ApiResponse.success(favoriteService.add(userId, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFavorite(
            @CurrentUser Long userId,
            @PathVariable Long id
    ) {
        favoriteService.delete(userId, id);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/by-record/{recordId}")
    public ApiResponse<Void> deleteFavoriteByRecordId(
            @CurrentUser Long userId,
            @PathVariable Long recordId
    ) {
        favoriteService.deleteByRecordId(userId, recordId);
        return ApiResponse.success(null);
    }
}
