# List a user's tasks

## What it does

Allow a user to list all tasks associated with their user id.

## Requirements

- Listing is performed on behalf of an acting user, for the tasks of a given user.
- Listing returns every task that belongs to that user, whatever its state (`PENDING` or `COMPLETED`), with its properties. Listing does not change any task.
- Checks are made in this order, stopping at the first one that fails:
  1. Authorization: the acting user must be the user whose tasks are asked for. Otherwise listing is refused as not authorized.
  2. That user must exist. Otherwise listing is refused because the user does not exist.
- Tasks are ordered by creation date, oldest first.
- A user with no tasks receives an empty list.

## Out of scope

- Filtering tasks by state or other properties.
- Choosing a different sort order.
- Pagination or limiting the number of tasks returned.
- Listing another user's tasks.
- Retrieving or changing a single task.

## Examples

- Acting user `7` lists user `7`'s tasks; every task of user `7` is returned, whatever its state, oldest first.
- Acting user `7` asks for user `8`'s tasks; listing is refused as not authorized, whether or not user `8` exists.
- Acting user `99`, who does not exist, asks for user `99`'s tasks; listing is refused because the user does not exist.
- Acting user `99`, who does not exist, asks for user `100`'s tasks; listing is refused as not authorized, because the authorization check comes first.
- Acting user `7` has no tasks; an empty list is returned.
