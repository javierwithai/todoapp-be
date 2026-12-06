# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next one. Each task adds a piece of code together with its tests. Do not change existing tests without permission: new tests go in new test classes. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished.

## Domain

[x]1. Add `TaskNotFoundException` (task id) and `TaskNotOwnedException` (task id and user id), the latter documented as deliberately hidden by the HTTP bridge.

[x]2. Add the `RetrieveTask` IN port and `TaskPersistence.find(Long taskId)`, with a placeholder in `TaskRepository` (it throws `UnsupportedOperationException`, with a `// TODO TODO_APP-48` comment and a test that expects the exception), as `WAY_OF_WORKING.md` describes.

[x]3. Add `RetrieveTaskService` (`@Service`, `@Transactional(readOnly = true)`). Tests: the owner gets the task with one lookup and no user check; a task of another user gives `TaskNotOwnedException`; no task gives `TaskNotFoundException`; a missing user is reported before either; a user who is not the same is refused before anything is looked up.

[x]4. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[x]5. Implement `TaskRepository.find` with Spring Data's `findById`, replacing the placeholder and removing its test. MySQL tests in a new class: no tasks at all, other tasks but not this one, the task exists, and tasks of other users exist too.

[x]6. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[x]7. Structural: rename `CreateTaskResponse` to `TaskResponse` and move its mapping into `TaskAdapter` (needs `TaskAdapter` added to the `@Import` of `TaskControllerTest`, with the permission already given).

[x]8. Add `TASK_NOT_FOUND` and the advice handlers for the two task exceptions: the same 404 for both, with the on-purpose comment and the `WARN` log for `TaskNotOwnedException`. Tests call the handlers directly and check that the responses are identical.

[x]9. Add `RetrieveTaskAdapter` and the `GET` in `TaskController`, documented with all its responses and the on-purpose note on the 404 (`@MockitoBean RetrieveTask` added to `TaskControllerTest`, with the permission already given). New `@WebMvcTest` tests: success in each state, missing header or non-numeric ids, and each refusal, including identical bodies for a missing task and another user's task.

[x]10. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[x]11. Add an end-to-end test: a user creates a task and retrieves it, and the same request for another user's task gets the same 404 as for a task that doesn't exist. Keep the test independent using the established end-to-end cleanup.

[x]12. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes, that no TODO that names `TODO_APP-48` is left in the code, and update the documentation if implementation decisions changed.
