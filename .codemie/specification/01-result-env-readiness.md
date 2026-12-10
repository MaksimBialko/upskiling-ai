# Plan: environment readiness check (discovery only)

Source spec: `01-validate-env-reainess.md`

## Context

The repo holds only `README.md`, `slides.md` and the spec. There is no `build.gradle` or `gradlew` yet, and no target Spring Boot version is stated anywhere. That affects the Java and Gradle checks.

## Steps

1. **Java.** Run `java -version` and `where java`, and check `JAVA_HOME`. Spring Boot 3.x needs JDK 17 or later. The target Boot version is unspecified, so record the JDK found and flag it as "compatible with Boot 3.x if 17+". The Boot version needs to be confirmed.
2. **Gradle.** There is no wrapper in the repo, so `./gradlew -v` will fail. Run `gradle -v` against any global install and record "wrapper not present (expected, project not initialised)". The wrapper is generated later, outside this step.
3. **Node and npm.** Run `node -v` and `npm -v`. Check that Node is an LTS release (even-numbered major).
4. **Git.** Run `git --version`, `git config --global user.name` and `git config --global user.email`.
5. **IDE.** Detect IntelliJ IDEA (`.idea` is already gitignored). Check the install path and the installed plugins (Java, Gradle, JS/TS). The plugin check may need manual confirmation in the IDE.
6. **Network and VPN.** Run `curl -I https://ai-proxy.lab.epam.com/anthropic` and check the status code. A 401 or 403 means the host is reachable and only the key is missing, which is fine for this step. A timeout or DNS failure means the VPN is down.
7. **DIAL API key.** Check whether a key is set in the environment variables or in `.codemie/codemie-cli.config.json`, without printing its value. If it is missing, the access request still needs filing. If it is present, run a trivial request to confirm it works.
8. **Jira access.** This can't be checked from the shell. It needs manual confirmation that comments and updates work on the story.

## Deliverable

A short note with a table: tool, version found, status (OK, missing or wrong version), notes. Below the table, list the access confirmations: VPN, DIAL key request, Jira.

## Constraints

- No installs and no code written.
- No secret values printed or stored.
- Only read-only version checks are run.

## Open questions

- Which Spring Boot version is the target? That decides the minimum JDK.
- Should the results note live in the repo (for example `.codemie/specification/`) or stay as a scratch file to paste into Jira?
