# Register a user — design proposal

## Overview

Add a `POST /v1/users` endpoint that validates a name and surname, creates a user through the domain service, and returns the saved user. Store the user in MySQL so the registration survives restarts.

## API

### `POST /v1/users`

Request body:

```json
{
  "name": "Ada",
  "surname": "Lovelace"
}
```

On success, return `201 Created`, a `Location` header pointing to `/v1/users/{userId}`, and:

```json
{
  "id": 1,
  "name": "Ada",
  "surname": "Lovelace",
  "creationDate": "2026-11-30T12:00:00Z"
}
```

The timestamp is an example; the service supplies the actual UTC instant.

## Domain model

Add these immutable, framework-free models:

- `NewUser`, with the name, surname, and creation date, for a user before persistence assigns its id.
- `User`, with:

  - `id: Long`
  - `name: String`
  - `surname: String`
  - `creationDate: Instant`

The registration use case accepts the supplied name and surname, obtains the current time from an injected `Clock`, creates a `NewUser`, and saves it through the OUT port. The repository returns the persisted `User` with its assigned id. The caller cannot supply the id or creation date. Names and surnames are trimmed before validation and storage; values that are empty after trimming are rejected, and the 25-character maximum applies to the trimmed value.

## Ports and service

- Add a `RegisterUser` IN port in `domain/services/inports`. Its input record contains the name and surname; its output is the created `User` model.
- Add a registration service in `domain/services`. It creates the model using the injected `Clock` and saves it through the OUT port.
- Add a user persistence OUT port in `domain/services/outports`, with an operation that accepts a `NewUser` and returns the persisted `User`.
- Keep the persistence transaction boundary on the service.

Duplicate name/surname pairs are allowed for now. Do not add a uniqueness check or unique database constraint for these fields.

## Controller and adapters

- Add a controller under `controller` with route `/v1/users`.
- Registration does not require a local acting-user id.
- Add a request DTO containing `name` and `surname`, and a response DTO containing `id`, `name`, `surname`, and `creationDate`.
- Validate request shape and field constraints with a controller validator, not Bean Validation annotations. Report all detected field violations together.
- Use a controller adapter to map the request DTO to the IN port input and the returned `User` model to the response DTO.
- Document the endpoint and its responses with OpenAPI annotations in the controller package.

## Persistence

- Add a user repository in its own `repository` subpackage, with an adapter implementing the OUT port.
- Keep the JPA entity inside that repository. Persist the name, surname, and creation timestamp; let MySQL assign the id.
- Add a Flyway migration with non-null name and surname columns of length 25 and a non-null creation timestamp.
- Map the timestamp to and from `Instant`; configure/use UTC consistently for persistence.

## Errors

- Missing, empty, or overlong name/surname: `400 VALIDATION_FAILED`, with violations for the affected fields.
- Unexpected persistence failures use the existing unexpected-error handling and are not reported as duplicate users.

## Resolved decisions and compatibility note

1. Registration does not require `Requesting-User-Id` or an existing local user. The API-wide authorization guidance describes that header as required, so registration is an explicit exception that should be reflected in the endpoint's controller and OpenAPI documentation. Authentication remains outside this service.
2. Name and surname are trimmed before validation and storage. Whitespace-only values are invalid; the maximum length is checked after trimming.
3. The user timestamp is named `creationDate` in the model and API response, and is represented as an ISO-8601 UTC instant.
## Scope

This ticket does not add user lookup, editing, deletion, or authentication. It does not define task behavior.
