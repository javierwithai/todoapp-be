# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next layer. Each task adds a piece of code together with its tests. Do not change existing tests without permission. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished.

## Domain

[x]1. Add the framework-free `NewUser` and `User` models (null checks only, no validation logic), the `RegisterUser` IN port and the `UserPersistence` OUT port.

[x]2. Add `UserValidator` in `domain/validators`, with the package's `package-info.java`, and its unit tests. It checks the trimmed name and surname: the reason `BLANK` for a value that is empty after trimming, `TOO_LONG` for one longer than 25 characters, `INVALID_CHARACTERS` for one with anything other than letters, spaces, hyphens, apostrophes and periods. It checks both values and throws one `InvalidUserDetailsException` listing every problem, in domain terms, with the maximum length. Tests: a whitespace-only value is `BLANK`; exactly 25 characters is accepted and 26 is `TOO_LONG` (limit cases); emojis, digits and other symbols are `INVALID_CHARACTERS`, letters of any language and the allowed marks are accepted; a blank name and a too-long surname are reported together in one exception.

[x]3. Implement `RegisterUserService` and its unit tests, as a plain class for now: it becomes a bean (`@Service`) in task 5, once `UserPersistence` has an implementation, so the Spring context can still start. The service trims the name and surname, validates the trimmed values with `UserValidator`, creates the `NewUser` with the trimmed values and the injected `Clock`, and saves it through the OUT port. Tests (OUT port mocked, fixed clock): name and surname are trimmed; an invalid value stops the registration before anything is saved; the creation time comes from the clock; the `User` returned by the OUT port is returned by the IN port. Cover the domain's meaningful branches.

[x]4. Run the normal tests and the SonarQube and JaCoCo analysis for this layer: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[x]5. Add the user JPA entity, the Spring Data repository, the repository that implements `UserPersistence`, its adapter mapping between the entity and the `NewUser`/`User` models, and the Flyway migration, and annotate `RegisterUserService` with `@Service`, with their TestContainers tests against MySQL. Persist the normalized name and surname values received from the domain and the UTC creation instant; allow duplicate name/surname pairs and let MySQL assign ids. Tests: saving and reading back a user, generated ids, timestamp mapping, a name and surname of exactly 25 characters (the columns' limit), and saving multiple users with the same name and surname.

[x]6. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[x]7. Add the registration request DTO (`RegisterUserRequest`, needed by the validator), the request's validator and its unit tests. It only checks that `name` and `surname` are present (`REQUIRED`); it does not trim, normalize or judge the values.

[x]8. Add `FieldViolation.Code.TOO_LONG` and map `InvalidUserDetailsException` to `400 VALIDATION_FAILED` in the advice, one violation per problem (`BLANK` becomes `REQUIRED`, `TOO_LONG` becomes `TOO_LONG`, `INVALID_CHARACTERS` becomes `INVALID`; the `TOO_LONG` message states the exception's limit, and the detail counts invalid fields), with a unit test calling the handler directly (as in `ApiExceptionHandlerFallbacksTest`).

[x]9. Add the registration response DTO, the controller adapter, and the `POST /v1/users` controller, documented with OpenAPI annotations (the endpoint and all its responses), and its `@WebMvcTest` tests. Return `201 Created`, the response body, and a `Location` header. Do not require `Requesting-User-Id` for registration. Tests: successful registration, missing fields, domain validation failures, and no requesting-user header required.

[x]10. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[x]11. Add an end-to-end test that registers a user through HTTP and verifies the successful response and persisted user. Include the important validation failure and duplicate-name success cases. Keep the test independent using the established end-to-end cleanup.

[x]12. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes and update the ticket documentation if implementation decisions changed.
