## Task 8: Chat Mock RAG APIs

**Files:**
- Create: `backend/src/main/java/com/smak/app/chat/ChatController.java`
- Create: `backend/src/main/java/com/smak/app/chat/ChatService.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatAskRequest.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatAnswerResponse.java`
- Create: `backend/src/main/java/com/smak/app/chat/dto/ChatHistoryResponse.java`
- Create: `backend/src/test/java/com/smak/app/chat/ChatServiceTest.java`

**Interfaces:**
- Consumes: `AiServiceAdapter.ask(String question)`, `ChatMessageRepository`, current user authentication.
- Produces: `/api/chat/ask`, `/api/chat/history`.

- [ ] **Step 1: Mark task in progress**

Update `T-008` to `in_progress`.

- [ ] **Step 2: Write failing chat test**

Test:

```java
ChatAnswerResponse answer = chatService.ask(userId, new ChatAskRequest("今天适合开业吗？"));
assertThat(answer.answer()).contains("命理");
assertThat(chatMessageRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Implement chat DTOs and service**

`ChatAskRequest` requires nonblank `question`, max 500 characters.

`ChatAnswerResponse` fields:

```java
String answer;
List<String> sources;
List<String> relatedQuestions;
LocalDateTime createdAt;
```

Mock answer must include “命理” and a disclaimer sentence.

- [ ] **Step 4: Implement controller**

Endpoints:

```text
POST /api/chat/ask
GET /api/chat/history
```

- [ ] **Step 5: Run tests and curl**

Run:

```bash
cd backend
mvn test -Dtest=ChatServiceTest
curl -s -X POST http://localhost:8080/api/chat/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"今天适合开业吗？"}'
```

Expected: test passes; curl returns answer, sources, relatedQuestions.

- [ ] **Step 6: Update project plan and commit**

Run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add mock chat APIs"
```
