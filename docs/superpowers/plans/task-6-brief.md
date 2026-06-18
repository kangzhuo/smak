## Task 6: Favorites

**Files:**
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteController.java`
- Create: `backend/src/main/java/com/smak/app/favorite/FavoriteService.java`
- Create: `backend/src/main/java/com/smak/app/favorite/dto/AddFavoriteRequest.java`
- Create: `backend/src/main/java/com/smak/app/favorite/dto/FavoriteResponse.java`
- Create: `backend/src/test/java/com/smak/app/favorite/FavoriteServiceTest.java`

**Interfaces:**
- Consumes: `CalcRecordRepository`, `FavoriteRepository`, current user authentication.
- Produces: `/api/favorites`, `/api/favorites/{id}`, `/api/favorites/by-record/{recordId}`.

- [ ] **Step 1: Mark task in progress**

Update `T-006` to `in_progress`.

- [ ] **Step 2: Write failing favorite service test**

Test behavior:

```java
FavoriteResponse first = favoriteService.add(userId, new AddFavoriteRequest(recordId));
FavoriteResponse second = favoriteService.add(userId, new AddFavoriteRequest(recordId));
assertThat(first.id()).isEqualTo(second.id());
assertThat(favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId)).hasSize(1);
```

- [ ] **Step 3: Implement favorite service**

Rules:

- If record does not belong to user, throw `NOT_FOUND`.
- If favorite exists, return existing favorite.
- If favorite does not exist, create it with `calcType` copied from record.
- Delete by favorite id checks user ownership.
- Delete by record id checks user ownership and is idempotent.

- [ ] **Step 4: Implement favorite controller**

Endpoints:

```text
GET /api/favorites
POST /api/favorites
DELETE /api/favorites/{id}
DELETE /api/favorites/by-record/{recordId}
```

- [ ] **Step 5: Run tests**

Run:

```bash
cd backend
mvn test -Dtest=FavoriteServiceTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Manual verification**

After creating a calc record, run:

```bash
curl -s -X POST http://localhost:8080/api/favorites \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"recordId":1}'
```

Expected response code `OK` and one favorite in `GET /api/favorites`.

- [ ] **Step 7: Update project plan and commit**

Update `T-006` to `completed`, then run:

```bash
git add backend docs/PROJECT_PLAN.md
git commit -m "feat: add favorite management"
```
