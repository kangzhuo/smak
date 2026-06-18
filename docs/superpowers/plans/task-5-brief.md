## Task 5: Calculation Adapters, Six Calculation APIs, and History

**Files:**
- Create: `backend/src/main/java/com/smak/app/adapter/AiServiceAdapter.java`
- Create: `backend/src/main/java/com/smak/app/adapter/MockAiServiceAdapter.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcType.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcController.java`
- Create: `backend/src/main/java/com/smak/app/calc/CalcService.java`
- Create: `backend/src/main/java/com/smak/app/calc/dto/*`
- Create: `backend/src/test/java/com/smak/app/calc/CalcServiceTest.java`

**Interfaces:**
- Consumes: current user authentication from Task 4 and `CalcRecordRepository` from Task 3.
- Produces: `/api/calc/bazi`, `/api/calc/constellation`, `/api/calc/tarot`, `/api/calc/name`, `/api/calc/zodiac`, `/api/calc/character`, `/api/calc/history`, `/api/calc/records/{id}`.

- [ ] **Step 1: Mark task in progress**

Update `T-005` to `in_progress` in `docs/PROJECT_PLAN.md`.

- [ ] **Step 2: Write failing calc service test**

Create `CalcServiceTest` that registers a user record directly, calls `calculateCharacter`, asserts record saved and summary returned.

Use expected assertions:

```java
assertThat(response.recordId()).isNotNull();
assertThat(response.result().summary()).contains("测字");
assertThat(calcRecordRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Run test and verify failure**

Run:

```bash
cd backend
mvn test -Dtest=CalcServiceTest
```

Expected: missing calc classes.

- [ ] **Step 4: Implement DTO contract**

Create records:

```java
public record CalcSectionResponse(String title, String content) {}
public record LuckyTipsResponse(String color, String number, String direction) {}
public record CalcResultResponse(String summary, Integer score, List<CalcSectionResponse> sections, List<String> suggestions, LuckyTipsResponse luckyTips, String disclaimer) {}
public record CalcResponse(Long recordId, String calcType, CalcResultResponse result, boolean favorite) {}
public record BaziRequest(LocalDate birthDate, String birthTime, Integer gender) {}
public record ConstellationRequest(String constellation, String range) {}
public record TarotRequest(String question, String spread) {}
public record NameRequest(String name, Integer gender) {}
public record ZodiacRequest(String zodiac, Integer birthYear, String range) {}
public record CharacterRequest(String character, String direction, String inputMethod) {}
```

Apply validation annotations: required fields use `@NotBlank` or `@NotNull`; character uses `@Size(min = 1, max = 1, message = "请输入单个汉字")`.

- [ ] **Step 5: Implement adapter**

`AiServiceAdapter`:

```java
public interface AiServiceAdapter {
    CalcResultResponse generateCalculation(String calcType, Object input);
    ChatAnswerResponse ask(String question);
}
```

`MockAiServiceAdapter.generateCalculation` returns stable structured result per type. For `character`, summary must include `测字` to satisfy test.

- [ ] **Step 6: Implement CalcService and controller**

`CalcService` responsibilities:

- validate user exists.
- call adapter.
- serialize request and result to JSON using `ObjectMapper`.
- save `CalcRecord`.
- list current user's history.
- load record by id and user id.

`CalcController` exposes six POST endpoints and two GET endpoints.

- [ ] **Step 7: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=CalcServiceTest
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 8: Manual verification**

After login, run:

```bash
curl -s -X POST http://localhost:8080/api/calc/character \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"character":"福","direction":"综合","inputMethod":"manual"}'
```

Expected JSON contains `recordId`, `summary`, `sections`, `suggestions`, `disclaimer`.

- [ ] **Step 9: Update project plan and commit**

Update `T-005` to `completed`, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add calculation APIs and history"
```
