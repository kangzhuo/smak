package com.smak.app.common.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {
    @Test
    void createsTokenAndParsesUserId() {
        JwtProperties properties = new JwtProperties("12345678901234567890123456789012", 3600L);
        JwtTokenProvider provider = new JwtTokenProvider(properties);

        String token = provider.createToken(7L, "13800138000");

        assertThat(provider.parseUserId(token)).isEqualTo(7L);
    }
}