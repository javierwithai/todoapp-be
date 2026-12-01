# Implementation tasks

Complete these tasks in order. Finish each layer, including its tests and quality analysis, before starting the next layer. Do not change existing tests without permission. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished.

## Domain

[x]1. Add the framework-free `NewUser` and `User` models (null checks only, no validation logic), the `RegisterUser` IN port and the `UserPersistence` OUT port.

[x]2. Add `UserValidator` in `domain/validators`, with the package's `package-info.java`. It checks the trimmed name and surname: the reason `BLANK` for a value that is empty after trimming, `TOO_LONG` for one longer than 25 characters. It checks both values and throws one `InvalidUserDetailsException` listing every problem, in domain terms.

[]3. Implement `RegisterUserService`: trim the name and surname, validate the trimmed values with `UserValidator`, create the `NewUser` with the trimmed values and the injected `Clock`, and save it through the OUT port.

[]4. Add the domain unit tests:
   - `UserValidator`: a whitespace-only value is `BLANK`; exactly 25 characters after trimming is accepted and 26 is `TOO_LONG` (limit cases); a blank name and a too-long surname are reported together in one exception.
   - `RegisterUserService` (OUT port mocked, fixed clock): name and surname are trimmed; an invalid value stops the registration before anything is saved; the creation time comes from the clock; the `User` returned by the OUT port is returned by the IN port. Cover the domain's meaningful branches.

[]5. Run the normal tests and the SonarQube and JaCoCo analysis for this layer: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Repository

[]6. Add the user JPA entity, the Spring Data repository, the repository that implements `UserPersistence`, its adapter mapping between the entity and the `NewUser`/`User` models, and the Flyway migration. Persist the normalized name and surname values received from the domain and the UTC creation instant; allow duplicate name/surname pairs and let MySQL assign ids.

[]7. Add TestContainers repository tests against MySQL: saving and reading back a user, generated ids, timestamp mapping, a name and surname of exactly 25 characters (the columns' limit), and saving multiple users with the same name and surname.

[]8. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## Controller

[]9. Add the registration request and response DTOs, controller adapter, validator, and `POST /v1/users` controller. The validator only checks that `name` and `surname` are present (`REQUIRED`); it does not trim, normalize or judge the values. Add `FieldViolation.Code.TOO_LONG`, and map `InvalidUserDetailsException` to `400 VALIDATION_FAILED` in the advice, one violation per problem (`BLANK` becomes `REQUIRED`, `TOO_LONG` becomes `TOO_LONG`). Return `201 Created`, the response body, and a `Location` header. Do not require `Requesting-User-Id` for registration.

[]10. Document the endpoint and all its responses with OpenAPI annotations. Add `@WebMvcTest` coverage for successful registration, missing fields, and domain validation failures, including that no requesting-user header is required. Add a unit test of the advice's new mapping, calling the handler directly (as in `ApiExceptionHandlerFallbacksTest`).

[]11. Run the normal tests and the SonarQube and JaCoCo analysis: `./mvnw test jacoco:report sonar:sonar`. Resolve failures and warnings before proceeding.

## End-to-end

[]12. Add an end-to-end test that registers a user through HTTP and verifies the successful response and persisted user. Include the important validation failure and duplicate-name success cases. Keep the test independent using the established end-to-end cleanup.

[]13. Run the complete build, including end-to-end tests: `./mvnw verify`. Confirm the SonarQube quality gate passes and update the ticket documentation if implementation decisions changed.
