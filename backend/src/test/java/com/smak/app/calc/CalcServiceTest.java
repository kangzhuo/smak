package com.smak.app.calc;

import com.smak.app.calc.dto.*;
import com.smak.app.user.User;
import com.smak.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CalcServiceTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CalcRecordRepository calcRecordRepository;

    @Test
    void calculatesCharacterAndSavesRecord() {
        // Create a test user first
        User user = new User();
        user.setPhone("13800138000");
        user.setPasswordHash("encoded");
        user = userRepository.save(user);
        Long userId = user.getId();

        // Create mocks and service
        MockAiServiceAdapter adapter = new MockAiServiceAdapter();
        CalcService service = new CalcService(userRepository, calcRecordRepository, adapter);

        // Calculate character
        CalcResponse response = service.calculateCharacter(userId, new CharacterRequest("福", "综合", "manual"));

        // Assertions
        assertThat(response.recordId()).isNotNull();
        assertThat(response.result().summary()).contains("测字");
        assertThat(calcRecordRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
    }
}
