## Task 7: Lunar Calendar APIs

**Files:**
- Create: `backend/src/main/java/com/smak/app/lunar/LunarController.java`
- Create: `backend/src/main/java/com/smak/app/lunar/LunarService.java`
- Create: `backend/src/main/java/com/smak/app/lunar/dto/*`
- Create: `backend/src/test/java/com/smak/app/lunar/LunarServiceTest.java`

**Interfaces:**
- Consumes: no authenticated user requirement for reads.
- Produces: `/api/lunar/today`, `/api/lunar/date`, `/api/lunar/month`, `/api/lunar/jiri`.

- [ ] **Step 1: Mark task in progress**

Update `T-007` to `in_progress`.

- [ ] **Step 2: Write failing lunar test**

Test stable same-date output:

```java
LunarDateResponse first = service.getDate(LocalDate.of(2026, 6, 17));
LunarDateResponse second = service.getDate(LocalDate.of(2026, 6, 17));
assertThat(first).isEqualTo(second);
assertThat(first.disclaimer()).isEqualTo("黄历内容由规则化 Mock 数据生成，仅供参考。");
```

- [ ] **Step 3: Implement DTOs**

Create:

```java
public record LunarDateResponse(LocalDate date, List<String> suitable, List<String> avoid, List<HourFortuneResponse> hours, String clashZodiac, String disclaimer) {}
public record HourFortuneResponse(String timeRange, String zodiac, String level, List<String> suitable, List<String> avoid) {}
public record LunarMonthDayResponse(LocalDate date, String level, List<String> suitable, List<String> avoid) {}
public record LunarMonthResponse(Integer year, Integer month, List<LunarMonthDayResponse> days) {}
public record JiriResponse(LocalDate date, String type, String reason) {}
```

- [ ] **Step 4: Implement deterministic service**

Use date hash:

```java
int seed = Math.abs(date.toString().hashCode());
```

Pick values from fixed arrays by modulo. Same date must produce same results. Month view loops through all days in month. Jiri returns dates where `(seed + type.hashCode()) % 3 == 0`, limited to 10 results.

- [ ] **Step 5: Implement controller**

Endpoints:

```text
GET /api/lunar/today
GET /api/lunar/date?date=2026-06-17
GET /api/lunar/month?year=2026&month=6
GET /api/lunar/jiri?type=结婚&startDate=2026-06-01&endDate=2026-06-30
```

- [ ] **Step 6: Run tests and manual curl**

Run:

```bash
cd backend
mvn test -Dtest=LunarServiceTest
curl -s "http://localhost:8080/api/lunar/date?date=2026-06-17"
```

Expected: test passes and curl returns `code: OK` with `suitable`, `avoid`, `hours`.

- [ ] **Step 7: Update project plan and commit**

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add deterministic lunar APIs"
```
