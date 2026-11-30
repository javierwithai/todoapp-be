# List a user's tasks

## What it does

Allow a user to list all tasks associated with their user id.

## Acceptance criteria

- Listing is performed on behalf of an acting user. If that user does not exist, the operation is refused.
- A user can list tasks only when the requested user id is their own.
- The list contains every task belonging to that user, both `PENDING` and `COMPLETED`.
- Tasks are ordered by creation date, oldest first.
- A user with no tasks receives an empty list.

## Out of scope

- Filtering tasks by state or other properties.
- Choosing a different sort order.
- Listing another user's tasks.

## Examples

- Acting user `7` lists user `7`'s tasks; all of user `7`'s pending and completed tasks are returned oldest first.
- Acting user `7` requests the list for user `8`; the operation is refused.
- Acting user `7` lists their tasks when they have none; an empty list is returned.
