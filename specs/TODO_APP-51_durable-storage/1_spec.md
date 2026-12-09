Ticket state: NOT_STARTED

# Preserve users and tasks across restarts

## What it does

Ensure that successfully saved users and tasks survive application shutdown and are available when the app starts again.

## Requirements

- Users and tasks that have been successfully created or otherwise modified are stored durably.
- After the app shuts down and starts again, the saved users and tasks and their saved properties are preserved.
- This applies to the user registration, task creation, and task completion operations.

## Out of scope

- Backups and disaster recovery beyond preserving saved data across application restarts.
- Data migration or import from another application.
