# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next one. Each task adds a piece of code together with its tests. Do not change existing tests without permission: new tests go in new test classes. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished. Keep the ticket state in `1_spec.md` up to date too.

## Domain

[x]1. Add `Task.start()` and `Task.complete(Instant now)`. Tests: starting a pending task, reopening a completed one (completion date removed), and completing a pending or in progress one with the given moment; starting a task in progress and completing a completed one have no effect.

[x]2. Add the `ChangeTaskState` IN port, `IllegalStateTransitionException`, and `TaskPersistence.lock` and `update`, with placeholders in `TaskRepository` (they throw `UnsupportedOperationException`, with a `// TODO(<date>, Javier) TODO_APP-50: implemented in Repositories` comment and a test that expects the exception), as `WAY_OF_WORKING.md` describes. Also add `ChangeTaskStateService` (`@Service`, `@Transactional`). Tests: each allowed transition is saved, with the moment of the `Clock` when completing; the current state saves nothing; going back to `PENDING` is illegal; an acting user who is not the same is refused before anything is looked up; the task is locked before it is retrieved; the refusals of `RetrieveTask` are passed on and nothing is saved.

[x]3. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[x]4. Implement `TaskRepository.update`, replacing its placeholder and removing its test. MySQL tests in a new class: updating saves the state and the completion date (in microseconds), removes the completion date, and leaves the other values and tasks as they were.

[x]5. Implement `TaskRepository.lock`, replacing its placeholder and removing its test. MySQL tests in a new class: a second transaction cannot lock a locked task until the first one ends, and then sees what the first one saved; locking a missing task does nothing.

[x]6. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[x]7. Add `ProblemCode.ILLEGAL_STATE_TRANSITION` (409) and its handler in the advice.

[x]8. Add `ChangeTaskStateRequest`, its validator, the input in `TaskAdapter` and the `PATCH` in `TaskController`, documented with all its responses (the setup of `TaskControllerTest`, `TaskControllerRetrieveTest` and `TaskControllerListTest` changes, with the permission already given in the design). New `@WebMvcTest` tests: success, missing header or non-numeric ids, a body that is missing or not JSON, a `state` that is missing, unknown or a number, and each refusal (403, 404, 409).

[x]9. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[x]10. Add an end-to-end test: a user creates a task, starts it, completes it and reopens it, with the database checked; a pending task is completed directly; going back to `PENDING`, from in progress or completed, gets 409; changing another user's task gets 403. Keep the test independent using the established end-to-end cleanup.

[x]11. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes, that no TODO that names `TODO_APP-50` is left in the code, update the documentation if implementation decisions changed, and set the ticket state to `FINISHED`.
