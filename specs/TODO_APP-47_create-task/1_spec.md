Ticket state: FINISHED

# Create a task

## What it does

Allow an existing user to create a task that belongs to them.

## Requirements

- Every task creation is performed on behalf of an acting user.
- Task fields
  - id. The database will assign it. Every saved task has one, and it cannot be changed.
  - title and description. Required.
    - Both are trimmed. A value that is empty after trimming is refused.
    - Title: at most 100 characters after trimming. Description: at most 1000 characters after trimming.
    - Any character is allowed, including digits, symbols and emojis. The exception is control characters: the title
      allows none, and the description allows only line breaks and tabs.
    - Duplicate titles and descriptions are allowed, even for the same user.
  - state. Enumeration. For the time being, just `PENDING`, `IN_PROGRESS` and `COMPLETED`.
    - `PENDING` means not yet started.
    - `IN_PROGRESS` means the task was started.
    - `COMPLETED` means the task is finished.
  - creation date. In UTC. Filled by the service with the exact creation moment, and cannot be changed.
  - completion date. In UTC. Filled by the service when the task moves to `COMPLETED`. A task has a completion date if,
    and only if, its state is `COMPLETED`.
- The caller provides only the title and description. The app sets every other field.
- A new task belongs to the acting user and starts in the `PENDING` state.
- A successfully created task is saved durably and remains available after the app restarts.
- Checks are made in this order, stopping at the first one that fails. They apply to requests that can be read, with
  title and description present:
  1. Authorization: the acting user must be the user the task is created for. Otherwise creation is refused as not
     authorized.
  2. Title and description must follow their rules. All problems are reported together.
  3. The acting user must exist. Otherwise creation is refused because the user does not exist.

## Out of scope

- Editing a task's title or description.
- Changing a task's state (starting or completing it).
- Deleting a task.
- Retrieving or listing tasks.

## Examples

- Acting user `7` creates `{title: "Buy milk", description: "Get milk on the way home"}`. The app returns a task with an assigned id, user `7`, state `PENDING`, a UTC creation date, and no completion date.
- Acting user `99` creates a task when user `99` does not exist. The operation is refused.
- Acting user `7` creates a task with an empty title. The operation is refused.
- Acting user `7` creates a task for user `8`. The operation is refused because they are not authorized.
- Acting user `7` creates `{title: "  Buy milk  ", description: "Get milk"}`. The task is created with the title `Buy milk`.
- Acting user `7` creates a task with a description made only of spaces. The operation is refused.
- Acting user `7` creates a task with a title of 100 characters and a description of 1000. It succeeds.
- Acting user `7` creates a task with a title of 101 characters and an empty description. The operation is refused, reporting both problems.
- Acting user `7` creates `{title: "Buy milk 🥛", description: "2 bottles\nSemi-skimmed"}`. It succeeds.
- Acting user `7` creates a task with a line break in the title. The operation is refused.
- Acting user `7` creates two tasks with the same title and description. Both are created, with different ids.
- Acting user `7` creates a task with an empty title for user `8`. The operation is refused as not authorized.
- Acting user `99`, who does not exist, creates a task with an empty title. The operation is refused because of the title.
