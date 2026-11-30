# Register a user

## What it does

Allow a person to register as a user of the todo app. The app assigns the new user's id.

## Acceptance criteria

- A user has an id of type Long, a name and a surname.
- Name and surname are required and cannot be empty.
- A user cannot be registered when a user with the same name and surname already exists.
- A successfully registered user is saved durably and remains available after the app restarts.

## Out of scope

- Editing or deleting users.
- Defining authentication or how a person proves their identity.

## Examples

- Registering `{name: "Ada", surname: "Lovelace"}` succeeds and returns a user with an app-assigned id.
- Registering `{name: "", surname: "Lovelace"}` is refused because the name is empty.
- Registering `{name: "Ada", surname: "Lovelace"}` when that name and surname are already registered is refused.
