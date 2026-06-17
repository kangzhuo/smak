package com.smak.app.favorite;

import com.smak.app.calc.CalcRecord;
import com.smak.app.calc.CalcRecordRepository;
import com.smak.app.favorite.dto.AddFavoriteRequest;
import com.smak.app.favorite.dto.FavoriteResponse;
import com.smak.app.user.User;
import com.smak.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class FavoriteServiceTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CalcRecordRepository calcRecordRepository;
    @Autowired
    private FavoriteRepository favoriteRepository;

    @Test
    void addsFavoriteIdempotently() {
        // Create test user
        User user = new User();
        user.setPhone("13800138000");
        user.setPasswordHash("encoded");
        user = userRepository.save(user);
        Long userId = user.getId();

        // Create test calc record
        CalcRecord record = new CalcRecord();
        record.setUserId(userId);
        record.setCalcType("BAZI");
        record.setInputData("{}");
        record.setResultData("{}");
        record.setSummary("测试");
        record = calcRecordRepository.save(record);
        Long recordId = record.getId();

        // Create service
        FavoriteService favoriteService = new FavoriteService(favoriteRepository, calcRecordRepository);

        // Add favorite first time
        FavoriteResponse first = favoriteService.add(userId, new AddFavoriteRequest(recordId));
        assertThat(first.id()).isNotNull();
        assertThat(first.recordId()).isEqualTo(recordId);
        assertThat(favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);

        // Add favorite second time - should return same one
        FavoriteResponse second = favoriteService.add(userId, new AddFavoriteRequest(recordId));
        assertThat(first.id()).isEqualTo(second.id());
        assertThat(favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
    }
}
