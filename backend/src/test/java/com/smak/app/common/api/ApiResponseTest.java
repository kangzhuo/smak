package com.smak.app.common.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {
    @Test
    void successWrapsDataWithOkCode() {
        ApiResponse<String> response = ApiResponse.success("hello");

        assertThat(response.code()).isEqualTo("OK");
        assertThat(response.message()).isEqualTo("success");
        assertThat(response.data()).isEqualTo("hello");
    }

    @Test
    void failureWrapsErrorCodeAndMessage() {
        ApiResponse<Object> response = ApiResponse.failure(ErrorCode.VALIDATION_ERROR, "手机号格式不正确");

        assertThat(response.code()).isEqualTo("VALIDATION_ERROR");
        assertThat(response.message()).isEqualTo("手机号格式不正确");
        assertThat(response.data()).isNull();
    }
}