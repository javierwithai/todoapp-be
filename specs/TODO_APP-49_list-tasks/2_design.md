# List a user's tasks: design

## Endpoint

`GET /v1/users/{userId}/tasks`, with the header `Requesting-User-Id`. It answers `200` with a bare JSON array of the
body of the task creation response, ordered by creation date, oldest first, with no `Location`:

```json
[ { "id": 12, "userId": 7, "title": "Buy milk", "description": "Get milk on the way home",
    "state": "PENDING", "creationDate": "2026-12-01T12:00:00Z", "completionDate": null },
  { "id": 15, "userId": 7, "title": "Pay rent", "description": "Before the 5th",
    "state": "COMPLETED", "creationDate": "2026-12-02T09:30:00Z", "completionDate": "2026-12-03T10:00:00Z" } ]
```

A user with no tasks gets `[]` with `200`, not `404`. The response is a bare array and not a wrapper: pagination is out of
scope, and adding it later would be a breaking change, so a new version anyway.

## Ports and service

- IN port `ListTasks`: `List<Task> list(Input)`, with `Input(requestingUserId, userId)`. It returns an empty list, never
  null.
- OUT port `TaskPersistence`: add `List<Task> findByUserId(Long userId)`. The persistence layer orders by
  `creationDate` ascending and then by `id`, so the order is deterministic when two tasks share a creation date.
- `ListTasksService` (`@Transactional(readOnly = true)`):
  1. `UserAuthorization.requireSameUser`.
  2. Find the user's tasks.
  3. If there are any, return them.
  4. Otherwise `EnsureUserExists` runs, throwing `UserNotFoundException` for a missing user. If the user exists, the
     empty list is returned.
- The order differs from the spec's: the tasks are picked up first and the user is checked only when there are none, so
  the common case costs one query. A user with tasks must exist (foreign key `fk_tasks_user`), so the responses are the
  same, and a comment in the service says so.

## Errors

| Case | Exception | Response |
|---|---|---|
| Header or id missing or not numbers | existing handling | 400 `VALIDATION_FAILED` |
| Acting user differs from the user in the path | `OperationNotAllowedException` | 403 `OPERATION_NOT_ALLOWED` |
| User doesn't exist | `UserNotFoundException` | 404 `USER_NOT_FOUND` |
| Unexpected failure | existing handling | 500 `INTERNAL_ERROR` |

No new exception, handler or `ProblemCode` is needed. Authorization runs first, so the 403 comes before the 404.

## Controller and persistence

- `TaskController` gets the `GET` method, documented with all its responses. It returns `List<TaskResponse>`, mapped
  with `TaskAdapter`, which also builds the input. It is the only task adapter: one per operation would give the
  controller more constructor parameters than SonarQube allows (`java:S107`).
- `TaskJpaRepository` gets the derived query `findByUserIdOrderByCreationDateAscIdAsc(Long userId)`.
  `TaskRepository.findByUserId` maps its result with the existing `TaskEntityAdapter`.
- No migration and no new index: the foreign key `fk_tasks_user` already indexes `user_id`.

## Existing tests

Only `TaskControllerTest` and `TaskControllerRetrieveTest` change, with permission, and only in their setup:
their `@Import` names `TaskAdapter` as the only adapter, and a `@MockitoBean ListTasks` is added. Their tests stay as they are,
and the new tests go in new classes.
