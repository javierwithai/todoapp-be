Ticket state: IN_PROGRESS

# Run SpotBugs and Semgrep with Maven

## What it does

Add two more static analysis tools to the build, next to SonarQube: SpotBugs, which looks for bugs and security problems in the compiled Java code, and Semgrep, which looks for insecure patterns in the source files, the web app's JavaScript included.

## Requirements

- SpotBugs runs with as many rules as possible: its highest effort, its lowest threshold (every finding is reported), and the Find Security Bugs and fb-contrib rule sets added.
- SpotBugs analyses the production code. Semgrep scans the production code and the web app's files. Neither looks at the tests.
- Semgrep runs in Docker, which the project already requires, so nothing else has to be installed. Its usage data is not sent anywhere.
- Semgrep's rules are Semgrep's public ones for Java and JavaScript, at a pinned version. Each developer's machine downloads them once, and they are never copied into this repository: their licence does not allow redistributing them, and the repository is to be public.
- Both are run by Maven:
  - `./mvnw verify` runs them after the tests.
  - Each one can also be run alone.
- Semgrep can be skipped explicitly with `-DskipSemgrep`, for working offline. SpotBugs has its own standard switch, `-Dspotbugs.skip`.
- A finding fails the build, naming the file and line and the rule.
- A finding in code that already exists is fixed. If it should be excluded instead, the exclusion has the reason written next to it, and needs the developer's permission.
- Both run at the end of every layer, together with the SonarQube analysis, and in the final `./mvnw verify` of every ticket.

## Out of scope

- Changing SonarQube's rules, its quality gate or the JaCoCo configuration.
- Running them anywhere other than the developer's machine (no CI).
- IDE plugins.

## Examples

- A method ignores the value returned by a call that must be checked. SpotBugs reports it with the file and line, and `./mvnw verify` fails.
- A SQL query is built by joining a request's text. Find Security Bugs reports it, and `./mvnw verify` fails.
- The web app's JavaScript writes a server text with `innerHTML`. Semgrep reports it with the file and line, and `./mvnw verify` fails.
- The code has no findings. `./mvnw verify` passes, and both tools say so.
- First `./mvnw verify` on a new machine: the Semgrep rules are downloaded. Later runs need no network.
- Docker is not running when Semgrep is due. The build fails saying so, instead of skipping the analysis without a word.
