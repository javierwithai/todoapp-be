Ticket state: NOT_STARTED

# Preserve users and tasks across restarts

## What it does

Ensure that successfully saved users and tasks survive application shutdown and are available when the app starts again.

An end-to-end test proves it by restarting the app. Production code changes only if the test finds a problem.

## Requirements

- Users and tasks that have been successfully created or otherwise modified are stored durably.
- After the app shuts down cleanly and starts again, the saved users and tasks and their saved properties are preserved.
- This applies to the user registration, task creation, and task state change operations.

## Out of scope

- Backups and disaster recovery beyond preserving saved data across application restarts.
- Data migration or import from another application.
- Database restarts: the database keeps running while the app restarts.
- Crashes or forced kills of the app or the database.

## Examples

In every example the app is shut down cleanly and started again, while the database keeps running.

- User `7` is registered as `{name: "Ada", surname: "Lovelace"}`. After the restart, user `7` still exists with the same name, surname and creation date.
- User `7` creates task `12` as `{title: "Buy milk 🥛", description: "2 bottles\nSemi-skimmed"}`. After the restart, task `12` still belongs to user `7`, is `PENDING`, has the same title, description and creation date, and has no completion date.
- Task `12` is set to `IN_PROGRESS`. After the restart, it is still `IN_PROGRESS`, with no completion date.
- Task `12` is completed at `2026-12-09T10:00:00Z`. After the restart, it is still `COMPLETED` with that completion date.
- Task `12` is completed and then set back to `IN_PROGRESS`. After the restart, it is `IN_PROGRESS` and still has no completion date.
- User `7` is registered and creates task `12` before the restart. After it, registering another user and creating another task give them new ids, and user `7` and task `12` do not change.
