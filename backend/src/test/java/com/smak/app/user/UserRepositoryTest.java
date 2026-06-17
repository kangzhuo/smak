package com.smak.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void findsUserByPhone() {
        User user = new User();
        user.setPhone("13800138000");
        user.setPasswordHash("hash");
        user.setNickname("用户1380");
        userRepository.save(user);

        Optional<User> found = userRepository.findByPhone("13800138000");

        assertThat(found).isPresent();
        assertThat(found.get().getNickname()).isEqualTo("用户1380");
    }
}