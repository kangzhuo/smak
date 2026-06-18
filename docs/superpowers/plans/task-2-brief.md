## Task 2: Backend Common API, Errors, Validation, and Security Shell

**Files:**
- Create: `backend/src/main/java/com/smak/app/common/api/ApiResponse.java`
- Create: `backend/src/main/java/com/smak/app/common/api/ErrorCode.java`
- Create: `backend/src/main/java/com/smak/app/common/exception/BusinessException.java`
- Create: `backend/src/main/java/com/smak/app/common/exception/GlobalExceptionHandler.java`
- Create: `backend/src/main/java/com/smak/app/common/security/JwtProperties.java`
- Create: `backend/src/main/java/com/smak/app/common/security/JwtTokenProvider.java`
- Create: `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`
- Create: `backend/src/test/java/com/smak/app/common/api/ApiResponseTest.java`
- Create: `backend/src/test/java/com/smak/app/common/security/JwtTokenProviderTest.java`

**Interfaces:**
- Consumes: Spring Boot skeleton from Task 1.
- Produces: `ApiResponse<T>`, `ErrorCode`, `BusinessException`, `JwtTokenProvider.createToken(Long userId, String phone)`, `JwtTokenProvider.parseUserId(String token)`, permissive security shell for public endpoints and future JWT filter.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md`:

```markdown
| T-002 | in_progress | 后端基础 | 实现后端通用响应、异常、校验和安全基础 | 正在实现 ApiResponse、错误码、全局异常、JWT 工具和安全配置 | 依赖 T-001 |
```

- [ ] **Step 2: Write failing tests for response and JWT**

Create `backend/src/test/java/com/smak/app/common/api/ApiResponseTest.java`:

```java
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
```

Create `backend/src/test/java/com/smak/app/common/security/JwtTokenProviderTest.java`:

```java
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
```

- [ ] **Step 3: Run tests and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=ApiResponseTest,JwtTokenProviderTest
```

Expected:

```text
Compilation failure
cannot find symbol
```

- [ ] **Step 4: Implement common API classes**

Create `backend/src/main/java/com/smak/app/common/api/ErrorCode.java`:

```java
package com.smak.app.common.api;

public enum ErrorCode {
    OK,
    VALIDATION_ERROR,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    DUPLICATE_RESOURCE,
    BUSINESS_ERROR,
    EXTERNAL_SERVICE_ERROR,
    INTERNAL_ERROR
}
```

Create `backend/src/main/java/com/smak/app/common/api/ApiResponse.java`:

```java
package com.smak.app.common.api;

public record ApiResponse<T>(String code, String message, T data) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ErrorCode.OK.name(), "success", data);
    }

    public static ApiResponse<Object> failure(ErrorCode code, String message) {
        return new ApiResponse<>(code.name(), message, null);
    }
}
```

Create `backend/src/main/java/com/smak/app/common/exception/BusinessException.java`:

```java
package com.smak.app.common.exception;

import com.smak.app.common.api.ErrorCode;

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
```

Create `backend/src/main/java/com/smak/app/common/exception/GlobalExceptionHandler.java`:

```java
package com.smak.app.common.exception;

import com.smak.app.common.api.ApiResponse;
import com.smak.app.common.api.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusiness(BusinessException ex) {
        HttpStatus status = switch (ex.getErrorCode()) {
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case DUPLICATE_RESOURCE -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(ApiResponse.failure(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String message = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return ResponseEntity.badRequest().body(ApiResponse.failure(ErrorCode.VALIDATION_ERROR, message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraint(ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.failure(ErrorCode.VALIDATION_ERROR, ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception ex) {
        return ResponseEntity.internalServerError().body(ApiResponse.failure(ErrorCode.INTERNAL_ERROR, "系统异常，请稍后重试"));
    }
}
```

- [ ] **Step 5: Implement JWT and security shell**

Create `backend/src/main/java/com/smak/app/common/security/JwtProperties.java`:

```java
package com.smak.app.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Long expiresInSeconds) {
}
```

Create `backend/src/main/java/com/smak/app/common/security/JwtTokenProvider.java`:

```java
package com.smak.app.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private final JwtProperties properties;
    private final SecretKey key;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(Long userId, String phone) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.expiresInSeconds());
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("phone", phone)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    public Long parseUserId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return Long.valueOf(claims.getSubject());
    }
}
```

Create `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`:

```java
package com.smak.app.common.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register", "/api/auth/login", "/api/lunar/**", "/actuator/health").permitAll()
                        .anyRequest().permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- [ ] **Step 6: Run tests and verify pass**

Run:

```bash
cd backend
mvn test -Dtest=ApiResponseTest,JwtTokenProviderTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 7: Update project plan and commit**

Update `docs/PROJECT_PLAN.md`:

```markdown
| T-002 | completed | 后端基础 | 实现后端通用响应、异常、校验和安全基础 | 已实现 ApiResponse、ErrorCode、BusinessException、GlobalExceptionHandler、JwtTokenProvider、SecurityConfig；相关测试通过 | 下一步实现数据库迁移、实体和 Repository |
```

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add backend common foundation"
```

Expected:

```text
[main ...] feat: add backend common foundation
```
