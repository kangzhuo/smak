## Task 4: Auth, User Profile, JWT Enforcement

**Files:**
- Create: `backend/src/main/java/com/smak/app/auth/AuthController.java`
- Create: `backend/src/main/java/com/smak/app/auth/AuthService.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/RegisterRequest.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/smak/app/auth/dto/AuthResponse.java`
- Create: `backend/src/main/java/com/smak/app/user/UserController.java`
- Create: `backend/src/main/java/com/smak/app/user/UserService.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UserProfileResponse.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UpdateProfileRequest.java`
- Create: `backend/src/main/java/com/smak/app/user/dto/UpdateSettingsRequest.java`
- Modify: `backend/src/main/java/com/smak/app/common/security/JwtAuthenticationFilter.java`
- Modify: `backend/src/main/java/com/smak/app/common/security/SecurityConfig.java`
- Create: `backend/src/test/java/com/smak/app/auth/AuthServiceTest.java`

**Interfaces:**
- Consumes: `UserRepository`, `JwtTokenProvider`, `PasswordEncoder`.
- Produces: `/api/auth/register`, `/api/auth/login`, `/api/auth/logout`, `/api/auth/me`, `/api/user/profile`, `/api/user/settings`.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md` with `T-004` as `in_progress`.

- [ ] **Step 2: Write failing auth service tests**

Create `backend/src/test/java/com/smak/app/auth/AuthServiceTest.java`:

```java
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
```

- [ ] **Step 3: Run tests and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=AuthServiceTest
```

Expected: compilation failure for missing auth classes.

- [ ] **Step 4: Implement auth DTOs and service**

Create DTO records with validation:

```java
package com.smak.app.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度必须为6到32位")
        String password
) {}
```

Create `LoginRequest` with same fields. Create `AuthResponse(String token, UserProfileResponse user)`.

Implement `AuthService`:

```java
package com.smak.app.auth;

import com.smak.app.auth.dto.AuthResponse;
import com.smak.app.auth.dto.LoginRequest;
import com.smak.app.auth.dto.RegisterRequest;
import com.smak.app.common.api.ErrorCode;
import com.smak.app.common.exception.BusinessException;
import com.smak.app.common.security.JwtTokenProvider;
import com.smak.app.user.User;
import com.smak.app.user.UserRepository;
import com.smak.app.user.dto.UserProfileResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.phone())) {
            throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, "手机号已注册");
        }
        User user = new User();
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname("用户" + request.phone().substring(7));
        User saved = userRepository.save(user);
        return toAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.phone())
                .orElseThrow(() -> new BusinessException(ErrorCode.BUSINESS_ERROR, "手机号或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "手机号或密码错误");
        }
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtTokenProvider.createToken(user.getId(), user.getPhone());
        return new AuthResponse(token, UserProfileResponse.from(user));
    }
}
```

- [ ] **Step 5: Implement current user security**

Create `JwtAuthenticationFilter` that reads `Authorization: Bearer <token>`, parses user id, and stores it in a request attribute `currentUserId`. Add it before `UsernamePasswordAuthenticationFilter`.

Update `SecurityConfig`:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/register", "/api/auth/login", "/api/lunar/**", "/actuator/health").permitAll()
    .anyRequest().authenticated())
```

- [ ] **Step 6: Implement controllers and user profile service**

Create endpoints:

```java
POST /api/auth/register -> ApiResponse<AuthResponse>
POST /api/auth/login -> ApiResponse<AuthResponse>
POST /api/auth/logout -> ApiResponse<Boolean>
GET /api/auth/me -> ApiResponse<UserProfileResponse>
GET /api/user/profile -> ApiResponse<UserProfileResponse>
PUT /api/user/profile -> ApiResponse<UserProfileResponse>
PUT /api/user/settings -> ApiResponse<UserProfileResponse>
```

Profile update must only update nickname, avatar, gender, birthDate. Settings update must only update fontSizeMode, voiceEnabled, darkMode.

- [ ] **Step 7: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=AuthServiceTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 8: Manual API verification**

Run backend and execute:

```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","password":"Passw0rd"}'
```

Expected JSON contains:

```json
{"code":"OK","message":"success","data":{"token":"...","user":{"phone":"13800138000"}}}
```

- [ ] **Step 9: Update project plan and commit**

Update `T-004` to `completed`, include test and curl verification, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add phone password authentication"
```
