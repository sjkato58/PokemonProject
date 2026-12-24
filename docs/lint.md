# Android lint

Lint looks for Android problems in the code, resources and manifest. Examples are calls that don't exist on the oldest
Android version we support, and resources that nothing uses.

It is part of the Android Gradle plugin, so there is no separate library or version to manage. It does not check code
style or the project's layers. [Detekt](detekt.md) does that.

## Running it

```bash
./gradlew :app:lintDebug
```

This covers `:app` and every Android module it uses. To check one module:

```bash
./gradlew :feature:home:ui:lintDebug
```

`./gradlew check` also runs lint, together with detekt and the unit tests.

**The console shows only the first problem.** The full list, with explanations, is in
`app/build/reports/lint-results-debug.html`.

## Where everything is

| File | Purpose |
|---|---|
| `build-logic/convention/src/main/kotlin/AndroidLint.kt` | Settings shared by every Android module |
| `build-logic/convention/src/main/kotlin/pokemon.android-library.gradle.kts` | Applies them to library and feature modules |
| `build-logic/convention/src/main/kotlin/pokemon.android-application.gradle.kts` | Applies them to `:app` and turns on the combined report |

## How it works

Both Android convention plugins call `configureProjectLint()`, so new Android modules are covered without extra setup.

| Setting | Effect | Why |
|---|---|---|
| `warningsAsErrors = true` | Any warning fails the build | Warnings are easy to ignore and build up |
| `checkDependencies = true` (`:app` only) | One run and one report for all Android modules | It can also see whether a resource is used by another module |
| `disable` | Turns off the checks below | See below |

These checks are off: `AndroidGradlePluginVersion`, `GradleDependency` and `NewerVersionAvailable`. They warn when a
newer version of a library or tool exists. With warnings as errors, someone else's release could break our build when
nothing here had changed. They would also flag versions we hold back on purpose, such as Coil and the Compose rules.

This means **lint won't tell you about library updates**, so check for those separately.

## Common tasks

### Fixing a finding

Open the HTML report. Each finding gives the location, the reason and the check's id, such as `NewApi`.

- **`NewApi`**: the call needs a newer Android version than our minimum (`androidMinSdk` in
  `gradle/libs.versions.toml`). Use an alternative, or check `Build.VERSION.SDK_INT` first, as `Theme.kt` does for
  dynamic colour.
- **`UnusedResources`**: delete the resource.

### Allowing an exception

Fix the code if you can. If the check is wrong for one place, suppress it there and say why.

In Kotlin:

```kotlin
@SuppressLint("CheckId") // Reason
```

In XML, with `xmlns:tools="http://schemas.android.com/tools"` on the root element:

```xml
<!-- Reason -->
<string name="example" tools:ignore="CheckId">Example</string>
```

If a check is wrong for the whole project, add its id to `disable` in `AndroidLint.kt`, with a comment.

## Limits

- It covers Android modules only. The pure Kotlin modules (`:domain:*`, `:data:data-base` and `:data:data-test`) are
  checked by detekt but not by lint.
- Updating the Android Gradle plugin can add new checks, so expect some new findings after an upgrade.
