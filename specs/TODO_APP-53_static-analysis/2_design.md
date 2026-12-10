# Run SpotBugs and Semgrep with Maven: design

No change to the app, its endpoints or its tests. Only `pom.xml`, two small configuration files, the docs and, if the
tools find anything, the fixes.

## SpotBugs

- `spotbugs-maven-plugin`, with its version and SpotBugs' pinned (the latest stable when it is added). It must support
  the Java 25 class files this project builds: that is checked first.
- `effort` Max and `threshold` Low. The plugins `com.h3xstream.findsecbugs:findsecbugs-plugin` and
  `com.mebigfatguy.fb-contrib:fb-contrib` are added to it.
- Goal `check` bound to `verify`, with `failOnError`. It analyses the production classes. Run alone:
  `./mvnw compile spotbugs:check`.
- Exclusions, if any, go in `spotbugs-exclude.xml`, each one with a comment saying why.

## Semgrep

- The rules: the `java` and `javascript` folders of Semgrep's public repository `semgrep/semgrep-rules`, at one pinned
  commit. The script `./semgrep-rules` (like `./sonar`) downloads that commit with git into `.semgrep-rules/`, which
  `.gitignore` excludes, and does nothing if it is already there. The commit is written at the top of the script.
  The rules are never committed: their licence (Semgrep Rules License v1.0) does not allow redistributing them, and
  the repository is to be public. To move to a newer version, change the commit and run the script.
- Run through `exec-maven-plugin`, bound to `verify`, in two executions, in this order: `semgrep-rules` runs the script,
  and `semgrep` runs the pinned image `semgrep/semgrep` with the project mounted:
  `semgrep scan --metrics=off --error --config .semgrep-rules/java --config .semgrep-rules/javascript src/main`.
  Only the rules are downloaded, once; the code is never uploaded. Run alone: `./mvnw exec:exec@semgrep-rules
  exec:exec@semgrep`.
- It scans `src/main`: production code and the web app's files. The tests are left out. A `.semgrepignore` file lists
  exclusions, each with a comment saying why.
- Both executions have `skip` set to the property `skipSemgrep`, `false` by default like `skipUTs`.
- No Docker or no network makes the command fail.

## Existing findings

The first run will probably report some. They are reviewed with the developer one at a time: fixed (a production fix
comes with its test, and an existing test is never changed without permission), or excluded with a reason and
permission.

## Docs

- `docs/WAY_OF_WORKING.md`: a layer is finished only when SpotBugs and Semgrep report nothing too.
- `docs/STACK.md`: the two tools.
- `README.md`: how to run them, alone and in `./mvnw verify`, and that the Semgrep rules are downloaded, never committed.
