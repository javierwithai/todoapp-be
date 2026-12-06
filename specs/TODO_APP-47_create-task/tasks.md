# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next one. Each task adds a piece of code together with its tests. Do not change existing tests without permission: new tests go in new test classes. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished.

## Domain

[x]1. Structural change: move the blank, length and allowed-characters checks from `UserValidator` into a package-private helper in `domain/validators`. The existing tests pass before and after, unchanged.

[x]2. Add the `TaskState`, `NewTask` and `Task` models, the `CreateTask` IN port and the `TaskPersistence` OUT port. Tests: a new task is `PENDING`, and the models reject nulls except a null completion date.

[x]3. Add `TaskValidator` and `InvalidTaskDetailsException`, using the shared helper. Tests: blank values; the limits (100 and 101, 1000 and 1001, counted in code points); emojis accepted; control characters, unpaired surrogates and line breaks in each field as the design says; all problems reported together.

[x]4. Add `UserAuthorization` and `OperationNotAllowedException`. Tests: the same user is allowed, a different one is refused.

[x]5. Add `UserPersistence.exists` with its implementation in `UserRepository` (in this task so the build keeps compiling), the `EnsureUserExists` IN port, `EnsureUserExistsService` (`@Service`) and `UserNotFoundException`. Tests: the service with the OUT port mocked; the repository against MySQL (no users, the user exists, only other users exist).

[x]6. Add `CreateTaskService`, as a plain class until `TaskPersistence` has an implementation. Tests (dependencies mocked, fixed clock): the order of the checks, nothing saved after a refusal, trimming, the creation date from the clock, and the saved task returned.

[x]7. Run the normal tests and the SonarQube and JaCoCo analysis for this layer: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[x]8. Add the task entity, Spring Data repository, repository, adapter and `V3__create_tasks.sql`, and annotate `CreateTaskService` with `@Service`. Tests against MySQL: a saved task reads back identical (with and without a completion date, every state), generated ids, titles and descriptions at their limits with emojis and line breaks, duplicates, microsecond timestamps, and a user that doesn't exist rejected by the foreign key.

[x]9. Add `spring.datasource.connection-fetch=lazy`, with a test that a task creation refused by authorization or validation takes no database connection.

[x]10. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[x]11. Add `CreateTaskRequest`, its validator and its unit tests. It only checks that `title` and `description` are present, and reports both together.

[IN PROGRESS]12. In the advice, first as a structural change, extract the methods that build the violations. Then add the `OPERATION_NOT_ALLOWED` and `USER_NOT_FOUND` codes and the handlers for the three new exceptions, with their tests.

[]13. Add the response DTO, the controller adapter and `TaskController`, documented with OpenAPI annotations (the endpoint and all its responses), and its `@WebMvcTest` tests: success with its `Location`, a missing header, fields or body, wrong types, and each domain refusal.

[]14. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[]15. Add an end-to-end test: a registered user creates a task, checked in the response and the database; and creating a task for another user is refused with 403, saving nothing. Keep the test independent using the established end-to-end cleanup.

[]16. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes and update the documentation if implementation decisions changed.
