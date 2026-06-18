## Task 3: Database Schema, Entities, and Repositories

**Files:**
- Create: `backend/src/main/resources/db/migration/V1__init_schema.sql`
- Create: `backend/src/main/java/com/smak/app/user/User.java`
- Create: `backend/src/main/java/com/smak/app/user/UserRepository.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcRecord.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcRecordRepository.java`
- Create: `backend/src/main/java/com/smak/app/favorite/Favorite.java`
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteRepository.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatMessage.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatMessageRepository.java`
- Create: `backend/src/test/java/com/smak/app/user/UserRepositoryTest.java`

**Interfaces:**
- Consumes: backend foundation from Task 2.
- Produces: MySQL schema and JPA repositories for `users`, `calc_records`, `favorites`, `chat_messages`.

- [ ] **Step 1: Mark task in progress**

Update `docs/PROJECT_PLAN.md` with `T-003` as `in_progress` and add it to “实施中任务”.

- [ ] **Step 2: Write repository test**

Create `backend/src/test/java/com/smak/app/user/UserRepositoryTest.java`:

```java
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
```

- [ ] **Step 3: Run test and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=UserRepositoryTest
```

Expected:

```text
Compilation failure
cannot find symbol
```

- [ ] **Step 4: Create Flyway migration**

Create `backend/src/main/resources/db/migration/V1__init_schema.sql`:

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    avatar VARCHAR(255) NULL,
    gender TINYINT NOT NULL DEFAULT 0,
    birth_date DATE NULL,
    font_size_mode VARCHAR(20) NOT NULL DEFAULT 'standard',
    voice_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    dark_mode BOOLEAN NOT NULL DEFAULT FALSE,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE calc_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    input_data JSON NOT NULL,
    result_data JSON NOT NULL,
    summary VARCHAR(500) NOT NULL,
    score INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_calc_records_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_calc_records_user_created (user_id, created_at),
    INDEX idx_calc_records_type (calc_type)
);

CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    calc_record_id BIGINT NOT NULL,
    calc_type VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_favorites_record FOREIGN KEY (calc_record_id) REFERENCES calc_records(id),
    UNIQUE KEY uk_favorites_user_record (user_id, calc_record_id),
    INDEX idx_favorites_user_created (user_id, created_at)
);

CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    sources_json JSON NOT NULL,
    related_questions_json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_messages_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_chat_messages_user_created (user_id, created_at)
);
```

- [ ] **Step 5: Implement entities and repositories**

Create `backend/src/main/java/com/smak/app/user/User.java` with fields from schema, getters and setters. Use `@PrePersist` to set default nickname if blank:

```java
package com.smak.app.user;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String nickname;

    private String avatar;
    private Integer gender = 0;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "font_size_mode", nullable = false)
    private String fontSizeMode = "standard";

    @Column(name = "voice_enabled", nullable = false)
    private Boolean voiceEnabled = false;

    @Column(name = "dark_mode", nullable = false)
    private Boolean darkMode = false;

    private Integer status = 1;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        if (nickname == null || nickname.isBlank()) {
            nickname = "用户" + phone.substring(Math.max(0, phone.length() - 4));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getFontSizeMode() { return fontSizeMode; }
    public void setFontSizeMode(String fontSizeMode) { this.fontSizeMode = fontSizeMode; }
    public Boolean getVoiceEnabled() { return voiceEnabled; }
    public void setVoiceEnabled(Boolean voiceEnabled) { this.voiceEnabled = voiceEnabled; }
    public Boolean getDarkMode() { return darkMode; }
    public void setDarkMode(Boolean darkMode) { this.darkMode = darkMode; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

Create `backend/src/main/java/com/smak/app/user/UserRepository.java`:

```java
package com.smak.app.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByPhone(String phone);
    Optional<User> findByPhone(String phone);
}
```

Create `CalcRecord`, `Favorite`, `ChatMessage` entities with the schema fields and repositories:

```java
// CalcRecordRepository methods
List<CalcRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
Optional<CalcRecord> findByIdAndUserId(Long id, Long userId);

// FavoriteRepository methods
List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
Optional<Favorite> findByUserIdAndCalcRecordId(Long userId, Long calcRecordId);
boolean existsByUserIdAndCalcRecordId(Long userId, Long calcRecordId);

// ChatMessageRepository methods
List<ChatMessage> findByUserIdOrderByCreatedAtDesc(Long userId);
```

- [ ] **Step 6: Run repository test**

Run:

```bash
cd backend
mvn test -Dtest=UserRepositoryTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 7: Verify Flyway with Docker MySQL**

Run:

```bash
docker compose up -d mysql redis
cd backend
mvn spring-boot:run
```

Expected startup log includes:

```text
Successfully applied 1 migration to schema `smak`
Started SmakApplication
```

Stop with `Ctrl+C` after verification.

- [ ] **Step 8: Update project plan and commit**

Update `T-003` to `completed`, record Flyway and repository test results, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add database schema and repositories"
```
