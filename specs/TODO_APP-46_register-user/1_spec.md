Ticket state: FINISHED

# Register a user

## What it does

Allow a person to register as a user of the todo app. The app assigns the new user's id.

## Requirements

- A user has an id of type Long, a name and a surname.
- Name and surname are required and cannot be empty. At most 25 characters each.
- Name and surname may only contain letters (of any language, accented letters included), spaces, hyphens, apostrophes
  and periods. No emojis, digits or other symbols.
- Duplicate name and surname pairs are allowed for now.
- A successfully registered user is saved durably and remains available after the app restarts.
- We have to know when the user was created. UTC time from the server.

## Out of scope

- Editing or deleting users.
- Defining authentication or how a person proves their identity.

## Examples

- Registering `{name: "Ada", surname: "Lovelace"}` succeeds and returns a user with an app-assigned id.
- Registering `{name: "", surname: "Lovelace"}` is refused because the name is empty.
- Registering `{name: "Jean-Luc", surname: "O'Brien"}` succeeds: hyphens and apostrophes are allowed.
- Registering `{name: "Ada 😀", surname: "Lovelace"}` is refused because the name contains an emoji.
- Registering `{name: "Ada", surname: "Lovelace"}` when that name and surname are already registered succeeds and creates another user with a distinct app-assigned id.
