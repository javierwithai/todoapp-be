# Preserve users and tasks across restarts: design

## Production code

No new models, ports, endpoints, errors, authorization or migrations. Users and tasks are already stored in MySQL. If the
test finds a problem, its fix is agreed before it is made.

## How the app is restarted

A new end-to-end test, `RestartTest`, runs the packaged jar as a separate process, like a deployed app:

1. Start a MySQL container of its own, which keeps running for the whole test.
2. Start the jar against it, and wait until it answers.
3. Create the data through the API.
4. Stop the process normally (SIGTERM) and wait until it has exited.
5. Start the jar again against the same database, and check the data.

Why a separate process: nothing kept in memory can survive the restart, and the app runs without any test code or test
migrations on its classpath.

- The database is new and the app migrates it from empty, so no cleanup is needed. The test does not use
  `@EndToEndTest`, whose app runs inside the test's process, but it also runs one after another with the other
  end-to-end tests.
- The test takes the newest jar in `target/`. If there is none, or `pom.xml`, `.env` or anything in `src/main` changed
  after it was built, the test first builds it (`./mvnw package`, skipping the tests). So it also runs on its own from
  the IDE, never against old code. `./mvnw verify` has just built the jar, so nothing is built twice.
- It relies on a normal process stop being a clean shutdown, which is true on macOS and Linux, not on Windows.

## What is checked

One test with one restart. Before it:

- A user is registered.
- That user has four tasks: one pending, one in progress, one completed, and one completed and then reopened.

After it:

- The user's row and the four task rows in the database are the same as before the restart. The user is read from the
  database because no endpoint returns a user.
- Listing the user's tasks through the API gives the same response as before the restart.
- Registering another user and creating another task give them new ids, and the earlier rows do not change.

The app runs with its real clock, so the dates are compared with the ones read before the restart, not with the fixed
moments of the spec's examples.

## Existing tests

No existing test changes. One piece of shared test code does, with permission: the constant `MYSQL_IMAGE` in
`TestcontainersConfiguration` becomes public, so that `RestartTest` uses the same MySQL image without writing it twice.
