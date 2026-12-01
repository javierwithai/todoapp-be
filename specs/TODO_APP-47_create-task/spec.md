# Create a task

## What it does

Allow an existing user to create a task that belongs to them.

## Acceptance criteria

- Every task creation is performed on behalf of an acting user. If that user does not exist, creation is refused.
- Title and description are required and cannot be empty.
- The app assigns the task's id.
- A new task belongs to the acting user and starts in the `PENDING` state.
- The task's creation date is set automatically to the exact creation moment in UTC and cannot be changed.
- A new task has no completion date while it is `PENDING`.
- A successfully created task is saved durably and remains available after the app restarts.

## Out of scope

- Editing a task's title or description.
- Completing or deleting a task.

## Examples

- Acting user `7` creates `{title: "Buy milk", description: "Get milk on the way home"}`. The app returns a task with an assigned id, user `7`, state `PENDING`, a UTC creation date, and no completion date.
- Acting user `99` creates a task when user `99` does not exist. The operation is refused.
- Acting user `7` creates a task with an empty title. The operation is refused.
