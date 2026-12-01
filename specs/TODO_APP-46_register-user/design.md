# Register a user â design proposal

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

On success, return `201 Created`, a `Location` header pointing to `/v1/users/{userId}` (a path including the context path, with no scheme or host, so it stays right behind the gateway), and:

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

The registration use case accepts the supplied name and surname, obtains the current time from an injected `Clock`, creates a `NewUser`, and saves it through the OUT port. The repository returns the persisted `User` with its assigned id. The caller cannot supply the id or creation date. Names and surnames are trimmed and validated in the domain before the `NewUser` is created (see Validation).

## Ports and service

- Add a `RegisterUser` IN port in `domain/services/inports`. Its input record contains the name and surname; its output is the created `User` model.
- Add a registration service in `domain/services`. It trims the name and surname, validates the trimmed values with `UserValidator`, then creates the `NewUser` with the trimmed values and the injected `Clock`, and saves it through the OUT port.
- Add a user persistence OUT port in `domain/services/outports`, with an operation that accepts a `NewUser` and returns the persisted `User`.
- Keep the persistence transaction boundary on the service.

Duplicate name/surname pairs are allowed for now. Do not add a uniqueness check or unique database constraint for these fields.

## Validation

Validation is split as `docs/ARCHITECTURE.md` requires: the controller only checks that the request can be read, and every rule about the values is in the domain.

- Controller: the controller validator only checks that `name` and `surname` are present (a missing field gives `REQUIRED`). Wrong types and unreadable bodies are detected by Spring. It does not check blank values or lengths.
- Domain: `UserValidator` in `domain/validators` holds the rules about a user's values. `RegisterUserService` calls it with the trimmed name and surname before creating the `NewUser`:
  - empty after trimming: reason `BLANK`;
  - longer than 25 characters after trimming: reason `TOO_LONG`.
  - containing anything other than letters (of any language, accented letters included), spaces, hyphens, apostrophes
    (' or ’) and periods, e.g. an emoji or a digit: reason `INVALID_CHARACTERS`.
  - A value can have two problems (too long and invalid characters): both are reported. A blank value is only `BLANK`.
- `UserValidator` checks both values and throws one `InvalidUserDetailsException` listing every problem, in domain terms (which property, which reason) and carrying the maximum length, with no HTTP data. A blank name and a too-long surname give two violations in one response.
- The controller advice maps `InvalidUserDetailsException` to `400 VALIDATION_FAILED`, one violation per problem: `BLANK` becomes the code `REQUIRED`, `TOO_LONG` becomes the code `TOO_LONG` (a new value of `FieldViolation.Code`), and `INVALID_CHARACTERS` becomes the existing code `INVALID`. The field is the property's name as the client sent it (`name`, `surname`). The `TOO_LONG` message states the limit the exception carries. The problem's detail counts invalid fields, not violations.

## Controller and adapters

- Add a controller under `controller` with route `/v1/users`.
- Registration does not require a local acting-user id.
- Add a request DTO containing `name` and `surname`, and a response DTO containing `id`, `name`, `surname`, and `creationDate`.
- Validate that the request can be read with a controller validator, not Bean Validation annotations: it only checks that `name` and `surname` are present (see Validation). The controller does not trim, normalize or judge the values. Report its violations together.
- Use a controller adapter to map the request DTO to the IN port input and the returned `User` model to the response DTO.
- Document the endpoint and its responses with OpenAPI annotations in the controller package.

## Persistence

- Add a user repository in its own `repository` subpackage. The repository implements the OUT port; its adapter maps between the JPA entity and the `NewUser`/`User` models.
- Keep the JPA entity inside that repository. Persist the name, surname, and creation timestamp; let MySQL assign the id.
- Add a Flyway migration with non-null name and surname columns of length 25 and a non-null creation timestamp.
- Map the timestamp to and from `Instant`; configure/use UTC consistently for persistence (`hibernate.jdbc.time_zone=UTC`).
- The repository's adapter truncates the timestamp to microseconds, the column's precision, so the user returned right after saving equals the one read back later.

## Errors

- Missing or malformed request fields: `400 VALIDATION_FAILED`, with violations for the affected fields.
- A name or surname that is empty after trimming (`REQUIRED`) or longer than 25 characters after trimming (`TOO_LONG`), or containing anything other than letters, spaces, hyphens, apostrophes and periods (`INVALID`): `400 VALIDATION_FAILED`, with one violation per problem, all reported together. `UserValidator` throws an `InvalidUserDetailsException` without HTTP-specific data, and the controller advice maps it to the existing validation response format (see Validation).
- Unexpected persistence failures use the existing unexpected-error handling and are not reported as duplicate users.

## Resolved decisions and compatibility note

1. Registration does not require `Requesting-User-Id` or an existing local user. The API-wide authorization guidance describes that header as required, so registration is an explicit exception that should be reflected in the endpoint's controller and OpenAPI documentation. Authentication remains outside this service.
2. The service trims name and surname; `UserValidator` rejects values that are empty after trimming (`REQUIRED`) and applies the 25-character maximum after trimming (`TOO_LONG`); names may only contain letters (any language), spaces, hyphens, apostrophes and periods (`INVALID`): no emojis, digits or other symbols.
3. The user timestamp is named `creationDate` in the model and API response, and is represented as an ISO-8601 UTC instant.
## Scope

This ticket does not add user lookup, editing, deletion, or authentication. It does not define task behavior.
