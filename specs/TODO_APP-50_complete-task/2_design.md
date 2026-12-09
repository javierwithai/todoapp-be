# Change the state of a task: design

## Endpoint

`PATCH /v1/users/{userId}/tasks/{taskId}`, with the header `Requesting-User-Id` and the body:

```json
{ "state": "COMPLETED" }
```

It answers `200` with the task as it is afterwards, in the body of the task creation response, with no `Location`:

```json
{ "id": 12, "userId": 7, "title": "Buy milk", "description": "Get milk on the way home",
  "state": "COMPLETED", "creationDate": "2026-12-01T12:00:00Z", "completionDate": "2026-12-09T10:00:00Z" }
```

`state` must be one of the strings `PENDING`, `IN_PROGRESS` or `COMPLETED`. Anything else, a number included, is
`400 VALIDATION_FAILED`.

## Model

`Task` gets one method per business operation, each returning a new task: `start()` (to `IN_PROGRESS`, with no
completion date, also when reopening a completed one) and `complete(Instant now)`.
Starting a task in progress and completing a completed one leave it as it is.

## Ports and service

- IN port `ChangeTaskState`: `Task change(Input)`, with `Input(requestingUserId, userId, taskId, state)`.
- OUT port `TaskPersistence`: add `void lock(Long taskId)`, which keeps others from changing the task until the
  transaction ends and does nothing if there is no such task, and `Task update(Task task)`, which saves its state and
  completion date.
- `ChangeTaskStateService` (`@Transactional`):
  1. `UserAuthorization.requireSameUser`, so a refused request never reaches the database.
  2. Lock the task.
  3. `RetrieveTask`, which makes the checks of the user and the task, in the spec's order.
  4. If the task is already in the requested state, return it without saving.
  5. If the transition is not allowed, throw `IllegalStateTransitionException`. The only one left after step 4 is
     going back to `PENDING`.
  6. Otherwise apply it, with the current moment from the injected `Clock`, and save it.

## Errors

| Case | Exception | Response |
|---|---|---|
| Header or ids missing or not numbers, unreadable body, `state` missing or not valid | existing handling and a new request validator | 400 `VALIDATION_FAILED` |
| Acting user differs from the user in the path | `OperationNotAllowedException` | 403 `OPERATION_NOT_ALLOWED` |
| User doesn't exist | `UserNotFoundException` | 404 `USER_NOT_FOUND` |
| Task doesn't exist, or belongs to another user | `TaskNotFoundException`, `TaskNotOwnedException` | the same 404 `TASK_NOT_FOUND` |
| Transition not allowed | `IllegalStateTransitionException` (task id, from, to) | 409 `ILLEGAL_STATE_TRANSITION` |
| Unexpected failure | existing handling | 500 `INTERNAL_ERROR` |

## Controller and persistence

- `TaskController` gets the `PATCH` method, documented with all its responses. A new `ChangeTaskStateRequest` DTO and
  its validator (`state` is present) are added, and `TaskAdapter` builds the input. The controller then has 7
  constructor parameters, the most SonarQube allows (`java:S107`).
- `TaskRepository.lock` reads the row with a write lock. `TaskRepository.update` changes the entity's state and
  completion date, truncated to microseconds like the creation date.
- No migration.

## Existing tests

`TaskControllerTest`, `TaskControllerRetrieveTest` and `TaskControllerListTest` change, with permission, and only in
their setup: the new validator is added to their `@Import`, and a `@MockitoBean ChangeTaskState` is added. Their tests
stay as they are, and the new tests go in new classes.
