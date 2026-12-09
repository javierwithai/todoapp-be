Ticket state: IN_PROGRESS

# Change the state of a task

## What it does

Allow the owner of a task to change the state of a task.

## Requirements

- A state change is performed on behalf of an acting user, for a task of a given user.
- Only the user associated with a task can change its state. 
- The flow goes like this
  - PENDING -> IN_PROGRESS -> COMPLETED
  - COMPLETED -> IN_PROGRESS
  - PENDING -> COMPLETED

  ```mermaid
  stateDiagram-v2
      [*] --> PENDING
      PENDING --> IN_PROGRESS
      PENDING --> COMPLETED
      IN_PROGRESS --> COMPLETED
      COMPLETED --> IN_PROGRESS
  ```
- Completing a task sets its completion date automatically to the exact current moment in UTC.
- Setting the state of a task to the state it is already in produces no effect.
- If a completed task goes back to IN_PROGRESS, the completion date is removed.
- A successful state change is saved durably and remains in effect after the app restarts.
- Trying to set an illegal transition gets rejected with an error.
- Checks are made in this order, stopping at the first one that fails. They apply to requests that can be read:
  1. Authorization: the acting user must be the user whose task is changed. Otherwise the change is refused as not authorized.
  2. That user must exist. Otherwise the change is refused because the user does not exist.
  3. The task must exist and belong to that user. Otherwise the change returns not found. Both cases get the same response, so that nobody can tell whether a task exists for someone else.
  4. The transition must be allowed. Otherwise the change is rejected as an illegal transition.

## Out of scope

- Editing task title or description.
- Deleting tasks.

## Examples

Task `12` belongs to user `7`.

Allowed transitions:

- Task `12` is `PENDING`; acting user `7` sets it to `IN_PROGRESS`. It becomes `IN_PROGRESS`, with no completion date.
- Task `12` is `PENDING`; acting user `7` sets it to `COMPLETED` at `2026-12-09T10:00:00Z`. It becomes `COMPLETED` with that completion date.
- Task `12` is `IN_PROGRESS`; acting user `7` sets it to `COMPLETED` at `2026-12-09T10:00:00Z`. It becomes `COMPLETED` with that completion date.
- Task `12` is `COMPLETED`; acting user `7` sets it to `IN_PROGRESS`. It becomes `IN_PROGRESS` and its completion date is removed.
- Task `12` was completed, then set back to `IN_PROGRESS`; acting user `7` completes it again at `2026-12-10T08:00:00Z`. Its completion date is `2026-12-10T08:00:00Z`.

The state it is already in:

- Task `12` is `PENDING`; acting user `7` sets it to `PENDING`. The request succeeds and nothing changes.
- Task `12` is `IN_PROGRESS`; acting user `7` sets it to `IN_PROGRESS`. The request succeeds and nothing changes.
- Task `12` was completed at `2026-12-09T10:00:00Z`; acting user `7` sets it to `COMPLETED` again. The request succeeds and the completion date stays `2026-12-09T10:00:00Z`.

Illegal transitions:

- Task `12` is `IN_PROGRESS`; acting user `7` sets it to `PENDING`. It is rejected as an illegal transition and the task does not change.
- Task `12` is `COMPLETED`; acting user `7` sets it to `PENDING`. It is rejected as an illegal transition and the task keeps its state and completion date.

Refusals:

- Acting user `7` changes a task of user `8`; it is refused as not authorized, whether or not user `8` or the task exists.
- Acting user `99`, who does not exist, changes a task of user `99`; it is refused because the user does not exist.
- Acting user `99`, who does not exist, changes a task of user `100`; it is refused as not authorized, because the authorization check comes first.
- Acting user `7` changes their task `404`, which does not exist; it returns not found.
- Acting user `7` changes, as their own, task `15`, which belongs to user `8`; it returns not found, with the same response as for a task that does not exist, and the task does not change.
- Task `15` is `COMPLETED` and belongs to user `8`; acting user `7` sets it, as their own, to `PENDING`. It returns not found, because that check comes before the transition one.

Restart:

- Acting user `7` completes task `12` and the app restarts. The task is still `COMPLETED` with the same completion date.
