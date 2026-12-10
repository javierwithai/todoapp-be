# Implementation tasks

Keep each task's state mark up to date: `[]` not started, `[IN PROGRESS]` in progress, `[x]` finished. Keep the ticket state in `1_spec.md` up to date too.

[x]1. Add SpotBugs to `pom.xml` as the design describes, after checking that it supports Java 25 class files. Run it and list what it reports, without fixing anything yet.

[x]2. Go through the SpotBugs findings with the developer, one at a time: fix or exclude. Fixes that change behaviour and fixes that do not are separate commits.

[x]3. Add the `./semgrep-rules` script and its `.gitignore` entry, as the design describes: it downloads the pinned commit of the Java and JavaScript rules into `.semgrep-rules/`, and does nothing if they are already there. Check that no rule file can be committed.

[x]4. Add Semgrep to `pom.xml` as the design describes. Run it and list what it reports, without fixing anything yet.

[x]5. Go through the Semgrep findings with the developer, one at a time: fix or exclude. Semgrep reported 0 findings: nothing to review, so no `.semgrepignore` exists.

[x]6. Update `docs/STACK.md` and `README.md`, including how to run each tool alone and the skip switches `-DskipSemgrep` and `-Dspotbugs.skip`.

[x]7. Run the complete build, including end-to-end tests: `./mvnw verify`, and the SonarQube analysis. Confirm that it all passes, that no TODO that names `TODO_APP-53` is left in the code, and set the ticket state to `FINISHED`.
