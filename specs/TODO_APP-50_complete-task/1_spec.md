Ticket state: NOT_STARTED

# Complete a task

## What it does

Allow the owner of a task to mark it as completed.

## Requirements

- Completion is performed on behalf of an acting user. If that user does not exist, the operation is refused.
- Only the user associated with a task can change its state. A task owned by someone else cannot be changed by the acting user.
- A task in `PENDING` or `IN_PROGRESS` transitions to `COMPLETED` when its owner completes it.
- Completing a task sets its completion date automatically to the exact current moment in UTC.
- Completing a task that is already `COMPLETED` succeeds without changing its original completion date.
- A completed task cannot transition back to `PENDING` or `IN_PROGRESS`.
- A successful state change is saved durably and remains in effect after the app restarts.

## Out of scope

- Reopening a completed task.
- Editing task title or description.
- Deleting tasks.

## Examples

- Acting user `7` completes their pending task `12`; it becomes `COMPLETED` with a UTC completion date.
- Acting user `7` completes their already completed task `12`; it remains completed and retains its original completion date.
- Acting user `7` tries to complete task `12`, which belongs to user `8`; the operation is refused.
