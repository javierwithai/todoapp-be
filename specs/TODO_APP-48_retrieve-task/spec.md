# Retrieve a task

## What it does

Allow a user to retrieve one of their tasks by task id.

## Acceptance criteria

- Retrieval is performed on behalf of an acting user. If that user does not exist, the operation is refused.
- If the task exists and belongs to the acting user, retrieval returns that task and its properties.
- If the task does not exist, retrieval behaves as if it does not exist.
- If the task belongs to another user, retrieval behaves as if it does not exist.

## Out of scope

- Retrieving another user's task.
- Listing tasks.
- Changing a task.

## Examples

- Acting user `7` retrieves task `12`, which belongs to user `7`; the task is returned.
- Acting user `7` retrieves task `12`, which belongs to user `8`; the result behaves as if task `12` does not exist.
- Acting user `7` retrieves task `404`, which does not exist; the result behaves as if task `404` does not exist.
