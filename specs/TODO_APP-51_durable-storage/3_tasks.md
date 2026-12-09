# Implementation tasks

Complete these tasks in order. Do not change existing tests or shared test code without permission. Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished. Keep the ticket state in `1_spec.md` up to date too.

There are no Domain, Repositories or Controller tasks: the ticket adds no production code (`2_design.md`).

## End-to-end

[x]1. Make `TestcontainersConfiguration.MYSQL_IMAGE` public, with the permission already given in the design. A structural change, committed on its own.

[x]2. Add `RestartTest` and pass it the path of the jar from Failsafe in `pom.xml`, as `2_design.md` describes. As an end-to-end test it has no skeleton or failing run: it is written, approved and then run. If it finds a problem in the app, agree the fix before making it.

[x]3. Make `RestartTest` build the jar itself when it is missing or out of date, so that it also runs from the IDE, and remove the path that Failsafe passed to it, as `2_design.md` describes.

[x]4. Run the complete build, including end-to-end tests: `./mvnw verify`. Run the analysis (`./mvnw test jacoco:report sonar:sonar`) and confirm the SonarQube quality gate passes, that no TODO that names `TODO_APP-51` is left in the code, update the documentation if implementation decisions changed, and set the ticket state to `FINISHED`.
