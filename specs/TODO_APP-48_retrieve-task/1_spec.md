Ticket state: FINISHED

# Retrieve a task

## What it does

Allow a user to retrieve one of their tasks by task id.

## Requirements

- Retrieval is performed on behalf of an acting user, for the tasks of a given user.
- If the task exists and belongs to that user, retrieval returns it with its properties, whatever its state. Retrieval does not change any value of the task.
- A task that does not exist and a task that belongs to another user get the same response, so that nobody can tell whether a task exists for someone else.
- Checks are made in this order, stopping at the first one that fails. They apply to requests that can be read:
  1. Authorization: the acting user must be the user whose tasks are asked for. Otherwise retrieval is refused as not authorized.
  2. The acting user and the user whose tasks are asked for must exist. Otherwise retrieval is refused because the user does not exist.
  3. The task must exist and belong to that user. Otherwise retrieval returns not found.

## Out of scope

- Retrieving another user's task.
- Listing tasks.
- Changing a task.

## Examples

- Acting user `7` retrieves task `12`, which belongs to user `7`; the task is returned.
- Acting user `7` retrieves task `12`, which belongs to user `8`; retrieval returns not found, as if task `12` did not exist.
- Acting user `7` retrieves task `404`, which does not exist; retrieval returns not found, as if task `404` did not exist.
- Acting user `7` retrieves their `COMPLETED` task `12`; the task is returned with its completion date.
- Acting user `7` retrieves their `PENDING` task `13`; the task is returned with no completion date.
- Acting user `7` retrieves task `12` of user `8`; the operation is refused as not authorized, whether or not that task exists.
- Acting user `99`, who does not exist, retrieves task `12` of user `99`; the operation is refused because the user does not exist.
- Acting user `7` retrieves task `12`, which belongs to user `8`, and task `404`, which does not exist; both get exactly the same response.
- Acting user `7` retrieves their task `12` twice; both times it is returned with the same values.
