package com.smak.app.auth;

import com.smak.app.auth.dto.AuthResponse;
import com.smak.app.auth.dto.LoginRequest;
import com.smak.app.auth.dto.RegisterRequest;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.common.security.JwtProperties;
import com.smak.app.common.security.JwtTokenProvider;
import com.smak.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AuthServiceTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void registersAndLogsInUser() {
        AuthService service = new AuthService(userRepository, new BCryptPasswordEncoder(), new JwtTokenProvider(new JwtProperties("12345678901234567890123456789012", 3600L)));

        AuthResponse registered = service.register(new RegisterRequest("13800138000", "Passw0rd"));
        AuthResponse loggedIn = service.login(new LoginRequest("13800138000", "Passw0rd"));

        assertThat(registered.token()).isNotBlank();
        assertThat(loggedIn.user().phone()).isEqualTo("13800138000");
    }

    @Test
    void rejectsDuplicatePhone() {
        AuthService service = new AuthService(userRepository, new BCryptPasswordEncoder(), new JwtTokenProvider(new JwtProperties("12345678901234567890123456789012", 3600L)));
        service.register(new RegisterRequest("13800138000", "Passw0rd"));

        assertThatThrownBy(() -> service.register(new RegisterRequest("13800138000", "Passw0rd")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("手机号已注册");
    }
}
