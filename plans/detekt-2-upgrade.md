# Upgrading detekt from 1.23.8 to 2.0

**Status:** not started. Written 24 December 2026.

**Decision:** use the stable release, 1.23.8, and move to 2.0 only when there is a reason to.
Detekt 1.23.8 was added to the project on 24 December 2026.

## When to upgrade

Upgrade when any of these is true:

- Detekt 2.0 has a stable release. This is the preferred trigger.
- 1.23.8 fails to read our code. It was built for Kotlin 2.0 and the project uses 2.4, so newer syntax may break it.
- Gradle has to run on a JDK newer than 21. 1.23.8 fails on JDK 25.
- We want type-aware analysis (`detektMain`). On 1.23.8 it reported nothing in this project, even for known issues.

## What changes

| | 1.23.8 | 2.0 (tested with 2.0.0-alpha.8) |
|---|---|---|
| Plugin id | `io.gitlab.arturbosch.detekt` | `dev.detekt` |
| Gradle plugin artifact | `io.gitlab.arturbosch.detekt:detekt-gradle-plugin` | `dev.detekt:detekt-gradle-plugin` |
| Compose rules (`io.nlopez.compose.rules:detekt`) | 0.4.28 | 0.7.0 |
| JDK that Gradle runs on | 21 | 25 works |
| `ForbiddenImport` list key | `imports` | `forbiddenImports` |
| Structure rules | `layer-*.yml`, `feature-*.yml` and `screens.yml` | Can all live in `detekt.yml` |
| Unused private functions rule | `UnusedPrivateMember` | `UnusedPrivateFunction` |

## Steps

1. **Check for newer versions.** Look for a stable 2.0 and the Compose rules release that matches it, and read the
   [2.0 migration guide](https://detekt.dev/docs/next/introduction/migration) and
   [compatibility table](https://detekt.dev/docs/introduction/compatibility).
   Settings may have changed since alpha.8. If it is still an alpha, pin the exact version.
2. **Update `gradle/libs.versions.toml`** with the new plugin group and versions.
3. **Update the `pokemon.detekt` convention plugin** in `build-logic`:
   - Change the plugin id to `dev.detekt`.
   - Remove the `jvmTarget` override on the detekt tasks. It was not needed in the trial.
   - Keep `androidTest` listed as a source. 2.0 also skips that folder by default.
   - Remove the `detektScreens` task and the code that picks a config file per layer. They exist only because
     1.23.8 allows one `ForbiddenImport` setup per run.
4. **Update the config** in `config/detekt`:
   - Rename `imports` to `forbiddenImports`.
   - Move the `layer-*.yml`, `feature-*.yml` and `screens.yml` rules into `detekt.yml`, using the form shown below,
     and delete those files. Limit the Screen rule with `includes: ['**/*Screen.kt']`.
   - Update any renamed rules, such as `UnusedPrivateMember`.
5. **Move Gradle back to JDK 25** (optional). This also restores the JDK download links:

   ```bash
   ./gradlew updateDaemonJvm --jvm-version=25
   ```

6. **Verify** using the checklist below.

### Layer rules in 2.0

Several copies of a rule can sit in one file, each with its own name after the slash and its own `includes`:

```yaml
style:
  ForbiddenImport/domain-layer:
    active: true
    includes: ['**/com/mtfuji/sakura/domain/**']
    forbiddenImports:
      - value: 'com.mtfuji.sakura.data.*'
        reason: 'domain must not depend on data.'
  ForbiddenImport/data-layer:
    active: true
    includes: ['**/com/mtfuji/sakura/data/**']
    forbiddenImports:
      - value: 'com.mtfuji.sakura.feature.*'
        reason: 'data must not depend on features.'
```

## Verify

- [ ] Add a temporary forbidden import in `domain`, `data`, a feature, a `*Screen.kt` file and `androidTest`.
      Check that `./gradlew detekt` reports every one, then remove them.
- [ ] `./gradlew detekt` passes on the real code.
- [ ] The app builds, and the unit and UI tests pass.

## Afterwards (optional)

Turn on type-aware analysis with `./gradlew detektMain`. In the trial it reported `@Preview` functions as unused, so
set `UnusedPrivateFunction` to ignore functions annotated with `Preview` first. It also raised findings in `UiText.kt`,
`Type.kt`, `SearchRoute.kt` and `HomeScreen.kt` that need a decision.

## What has been tested

Tested in a scratch copy on 24 December 2026 with Kotlin 2.4.21, AGP 9.3.3, Gradle 9.5.0 and JDK 25:

- 2.0.0-alpha.8 ran on all 11 modules and caught every planted layer violation.
- `./gradlew detekt` passed once the existing findings were fixed.

Not tested: upgrading an existing 1.23.8 setup, and the full app build and tests with 2.0 installed.
