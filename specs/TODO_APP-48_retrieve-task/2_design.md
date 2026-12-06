# Retrieve a task: design

## Endpoint

`GET /v1/users/{userId}/tasks/{taskId}`, with the header `Requesting-User-Id`. It answers `200` with the body of the task
creation response, with no `Location`:

```json
{ "id": 12, "userId": 7, "title": "Buy milk", "description": "Get milk on the way home",
  "state": "PENDING", "creationDate": "2026-12-01T12:00:00Z", "completionDate": null }
```

## Ports and service

- IN port `RetrieveTask`: `Task retrieve(Input)`, with `Input(requestingUserId, userId, taskId)`.
- OUT port `TaskPersistence`: add `Optional<Task> find(Long taskId)`.
- `RetrieveTaskService` (`@Transactional(readOnly = true)`):
  1. `UserAuthorization.requireSameUser`.
  2. Find the task by its id.
  3. If it is found and its `userId` is the user in the path, return it.
  4. Otherwise `EnsureUserExists` runs first, throwing `UserNotFoundException` for a missing user. Then it throws
     `TaskNotFoundException` if there is no task, or `TaskNotOwnedException` if the task belongs to another user.
- The order differs from the spec's: the task is picked up first and the user is checked only on a miss, so the common
  case costs one query. The responses are the same, and a comment in the service says so.

## Errors

| Case | Exception | Response |
|---|---|---|
| Header or ids missing or not numbers | existing handling | 400 `VALIDATION_FAILED` |
| Acting user differs from the user in the path | `OperationNotAllowedException` | 403 `OPERATION_NOT_ALLOWED` |
| User doesn't exist | `UserNotFoundException` | 404 `USER_NOT_FOUND` |
| Task doesn't exist | `TaskNotFoundException` (task id) | 404 `TASK_NOT_FOUND`, "Task 12 does not exist." |
| Task belongs to another user | `TaskNotOwnedException` (task id, user id) | the same 404 `TASK_NOT_FOUND` response |
| Unexpected failure | existing handling | 500 `INTERNAL_ERROR` |

## Hiding that a task exists, on purpose

The business layer tells the truth: it throws `TaskNotOwnedException` when a task belongs to someone else. Only the HTTP
bridge hides it, mapping that exception to the same 404 response as a missing task, so a caller cannot find out whether
a task exists for someone else. This is deliberate, and it is documented in three places: the Javadoc of
`TaskNotOwnedException`, a comment at its handler in the advice, and the description of the 404 in the endpoint's
OpenAPI documentation. The handler logs a `WARN` with the ids only ("User 7 asked for task 12, which belongs to another
user"), since the log is the only place the difference survives.

## Controller and persistence

- `TaskController` gets the `GET` method, documented with all its responses. It uses `TaskResponse`.
- The response DTO `CreateTaskResponse` is renamed `TaskResponse`, and its mapping moves from `CreateTaskAdapter` to a
  new `TaskAdapter` that both operations use. `CreateTaskAdapter` keeps only `toInput`. A new `RetrieveTaskAdapter`
  builds the input.
- `TaskRepository.find` uses Spring Data's `findById`. No migration and no new query.

## Existing tests

Only `TaskControllerTest` changes, with permission, and only in its setup: `TaskAdapter` and `RetrieveTaskAdapter` are added to
its `@Import`, and a `@MockitoBean RetrieveTask` is added. Its tests stay as they are, and the new tests go in new classes.
