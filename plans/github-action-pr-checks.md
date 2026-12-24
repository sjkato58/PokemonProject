# GitHub Action for pull requests

**Status:** not started. Written 24 December 2026.

## Goal

Run detekt and all the unit tests on every pull request into `main`, so problems show up before merging.

Done means:

- A pull request with a detekt finding or a failing test shows a failed check.
- A clean pull request shows a passing check.
- The reports can be downloaded when a check fails.

## What it runs

```bash
./gradlew detekt test --continue
```

- `test` runs the unit tests in every module. Don't use `testDebugUnitTest`, which skips the pure Kotlin modules such
  as `:domain:domain`.
- `--continue` keeps going after a failure, so a detekt finding doesn't hide a failing test.

## The workflow

Create `.github/workflows/pr-checks.yml`:

```yaml
name: PR checks

on:
  pull_request:
    branches: [main]
  push:
    branches: [main]

permissions:
  contents: read

concurrency:
  group: pr-checks-${{ github.ref }}
  cancel-in-progress: true

jobs:
  checks:
    name: Detekt and unit tests
    runs-on: ubuntu-latest
    timeout-minutes: 20
    steps:
      - uses: actions/checkout@v7

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '21'

      - uses: gradle/actions/setup-gradle@v6
        with:
          cache-provider: basic

      - name: Run detekt and unit tests
        run: ./gradlew detekt test --continue

      - name: Upload reports
        if: failure()
        uses: actions/upload-artifact@v7
        with:
          name: reports
          path: |
            **/build/reports/detekt/
            **/build/reports/tests/
          retention-days: 7
```

Why it is set up this way:

| Part | Reason |
|---|---|
| `push` to `main` | Confirms `main` still passes after a merge, and saves the Gradle cache that pull requests reuse |
| `permissions: contents: read` | The job only needs to read the code |
| `concurrency` | A new push cancels the older run for the same pull request |
| Java 21 | Gradle is set to run on JDK 21, and detekt 1.23.8 fails on JDK 25 |
| `cache-provider: basic` | Uses open-source caching. The default, `enhanced`, has its own [licence terms](https://blog.gradle.org/github-actions-for-gradle-v6) |
| No Android setup step | GitHub's Ubuntu runners already include Android SDK 37 |

## Steps

1. Create a branch and add the workflow file. Check for newer versions of the four actions first.
2. Open a pull request and confirm the check runs and passes.
3. On that branch, push a commit with a forbidden import and a failing test. Confirm that:
   - the check fails
   - both problems are reported
   - the `reports` download contains the detekt and test reports
4. Remove that commit and confirm the check passes again.
5. Merge.
6. On GitHub, make the check required: in the repository settings, add a rule for `main` that requires the
   **Detekt and unit tests** check. Without this, a pull request can still be merged when the check fails.

## Not included

- **Android lint.** It is ready to add: change the command to `./gradlew detekt test :app:lintDebug --continue`, and add
  `**/build/reports/lint-results-*.html` to the uploaded files.
- **UI tests.** They need an emulator, which is slower and less reliable on GitHub. Consider running them nightly or
  after merging instead.
- **Dependabot.** It would report library updates, which lint is set not to do.

## What has been checked

Checked on 24 December 2026:

- The command passes in a fresh clone of the repository, without `local.properties`.
- `gradlew` is committed as executable, so it can run on Linux.
- The action versions are the latest releases, and the runner includes JDK 21 and Android SDK 37.

Not checked: the workflow has not been run on GitHub.
