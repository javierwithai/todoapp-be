# Create a task: design

## Endpoint

`POST /v1/users/{userId}/tasks`, with the header `Requesting-User-Id`.

```json
{ "title": "Buy milk", "description": "Get milk on the way home" }
```

Response: `201 Created`, with `Location: /todo-app/v1/users/7/tasks/12` (path with the context path, no scheme or host)
and:

```json
{ "id": 12, "userId": 7, "title": "Buy milk", "description": "Get milk on the way home",
  "state": "PENDING", "creationDate": "2026-12-01T12:00:00Z", "completionDate": null }
```

## Models

- `TaskState`: `PENDING`, `IN_PROGRESS`, `COMPLETED`.
- `NewTask(userId, title, description, creationDate)`. Its `state()` method always returns `PENDING`.
- `Task(id, userId, title, description, state, creationDate, completionDate)`. `completionDate` is nullable, documented
  as such. The constructor checks only for nulls; the service operations ensure that a task has a completion date only
  if it is `COMPLETED`.

## Ports, services and authorization

- IN port `CreateTask`: `Task create(Input)`, with `Input(requestingUserId, userId, title, description)`.
- IN port `EnsureUserExists`: `void ensureExists(Long userId)`. `EnsureUserExistsService` throws
  `UserNotFoundException` if the user doesn't exist.
- OUT port `TaskPersistence`: `Task save(NewTask)`.
- OUT port `UserPersistence`: add `boolean exists(Long userId)`.
- `UserAuthorization` (`domain/authorization`): `void requireSameUser(Long requestingUserId, Long userId)`, throwing
  `OperationNotAllowedException`.
- `CreateTaskService` (`@Transactional`):
  1. `UserAuthorization.requireSameUser`.
  2. Trim the title and description.
  3. `TaskValidator`.
  4. `EnsureUserExists`.
  5. Save the `NewTask`, dated from the injected `Clock`.

## Database connections

`spring.datasource.connection-fetch=lazy`, so a request refused before step 4 takes no database connection. A test
confirms it.

## Validation

- Controller (`CreateTaskRequestValidator`): only checks that `title` and `description` are present. A request it can't
  read is refused with 400 before authorization is checked.
- Domain (`TaskValidator`): `BLANK`, `TOO_LONG` (title over 100, description over 1000 code points) and
  `INVALID_CHARACTERS`. A blank value is only `BLANK`; otherwise all problems are reported.
  - Invalid in both: control characters and unpaired surrogates.
  - The description allows `\n`, `\r` and tab. The title also rejects the Unicode line and paragraph separators.
- First, as a structural change, the blank, length and allowed-characters checks move into a package-private helper in
  `domain/validators`, shared with `UserValidator`.
- `InvalidTaskDetailsException` has its own `Property` and `Reason` enums and carries both maximum lengths. In the
  advice, the user and task mappings share the methods that build the violations.

## Errors

| Case | Exception | Response |
|---|---|---|
| Header or field missing, wrong type, unreadable body | existing handling | 400 `VALIDATION_FAILED` |
| Requesting user differs from target user | `OperationNotAllowedException` (both ids) | 403 `OPERATION_NOT_ALLOWED` |
| Title or description breaks a rule | `InvalidTaskDetailsException` | 400 `VALIDATION_FAILED` |
| User doesn't exist | `UserNotFoundException` (user id) | 404 `USER_NOT_FOUND` |
| Unexpected failure | existing handling | 500 `INTERNAL_ERROR` |

Details: "User 7 is not allowed to perform this operation for user 8." and "User 99 does not exist."

## Controller and persistence

- `TaskController` with its request and response DTOs, validator, adapter and OpenAPI annotations covering all
  responses.
- `repository/task`: repository, Spring Data repository, entity and adapter. The entity holds `userId` as a plain value,
  with no JPA relationship.
- `V3__create_tasks.sql`: `title VARCHAR(100)`, `description VARCHAR(1000)`, `state VARCHAR(20)`,
  `creation_date DATETIME(6)`, all not null; nullable `completion_date DATETIME(6)`; a non-null `user_id` with a foreign
  key to `users`.
- Timestamps are truncated to microseconds, as for users.
