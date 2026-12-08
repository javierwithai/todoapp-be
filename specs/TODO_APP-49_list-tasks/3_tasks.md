# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next one. Each task adds a piece of code together with its tests. Do not change existing tests without permission: new tests go in new test classes. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished.

## Domain

[x]1. Add the `ListTasks` IN port and `TaskPersistence.findByUserId(Long userId)`, with a placeholder in `TaskRepository` (it throws `UnsupportedOperationException`, with a `// TODO(2026-12-06, Javier) TODO_APP-49: implemented in Repositories` comment and a test that expects the exception), as `WAY_OF_WORKING.md` describes.

[x]2. Add `ListTasksService` (`@Service`, `@Transactional(readOnly = true)`). Tests: the user gets their tasks with one lookup and no user check; no tasks for an existing user gives an empty list; no tasks for a missing user gives `UserNotFoundException`; an acting user who is not the same is refused before anything is looked up.

[x]3. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[x]4. Implement `TaskRepository.findByUserId` with the derived query `findByUserIdOrderByCreationDateAscIdAsc`, replacing the placeholder and removing its test. MySQL tests in a new class: no tasks at all, only other users' tasks, tasks of the user in any state oldest first without other users' tasks, and two tasks with the same creation date ordered by id.

[x]5. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[x]6. Add the list input to `TaskAdapter`, merging the other task adapters into it, and the `GET` in `TaskController`, documented with all its responses (`@MockitoBean ListTasks` added and the `@Import` adjusted in `TaskControllerTest` and `TaskControllerRetrieveTest`, with the permission already given in the design). New `@WebMvcTest` tests: success with tasks in each state, an empty list, missing header or non-numeric ids, and each refusal (403, 404).

[x]7. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[x]8. Add an end-to-end test: a user creates two tasks and lists them oldest first, listing another user's tasks gets 403, and a user who doesn't exist gets 404. Keep the test independent using the established end-to-end cleanup.

[x]9. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes, that no TODO that names `TODO_APP-49` is left in the code, and update the documentation if implementation decisions changed.
