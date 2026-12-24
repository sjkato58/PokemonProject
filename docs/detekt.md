# Detekt

[Detekt](https://detekt.dev) reads the Kotlin code without running it. In this project it checks two things:

- **Code style**, such as naming, unused code and unexplained numbers. This includes extra rules for Compose.
- **Project structure**: which layers may import from which.

It does not look for Android problems, such as calls that older phones don't support. [Lint](lint.md) does that.

## Running it

```bash
./gradlew detekt
```

Any finding fails the build. To check one module:

```bash
./gradlew :feature:home:ui:detekt
```

To see findings from every module at once, instead of stopping at the first module that fails:

```bash
./gradlew detekt --continue
```

`./gradlew check` also runs detekt, together with the unit tests and lint.

Each finding is printed with its file, line and usually the rule name in brackets. Every module also gets a report at
`<module>/build/reports/detekt/detekt.html`.

## Structure rules

| Code in | Must not import | Set in |
|---|---|---|
| `:domain:*` | `data`, `core`, features, Android | `layer-domain.yml` |
| `:data:*` | features, `core:ui` | `layer-data.yml` |
| `:feature:*` | `data`, `core:network` | `layer-feature.yml` |
| Each feature | any other feature | `feature-<name>.yml` |
| `*Screen.kt` in a feature | Koin | `screens.yml` |

The Koin rule keeps ViewModels in the Route, so a Screen only receives `state` and `onAction`.

`:app` and `:core:*` have no structure rules. They only get the style rules.

## Where everything is

| File | Purpose |
|---|---|
| `config/detekt/detekt.yml` | Style rules for every module |
| `config/detekt/layer-*.yml`, `feature-*.yml`, `screens.yml` | Structure rules |
| `build-logic/convention/src/main/kotlin/pokemon.detekt.gradle.kts` | Adds detekt to a module and picks its config files |
| `gradle/libs.versions.toml` | Versions of detekt and the Compose rules |

## How it works

The `pokemon.android-application`, `pokemon.android-library` and `pokemon.domain-module` plugins all apply
`pokemon.detekt`, so every module is checked without extra setup.

`pokemon.detekt` starts from detekt's default rules and adds `detekt.yml`. It then looks at the module's path to choose
the structure rules. For example, `:feature:home:ui` gets `detekt.yml`, `layer-feature.yml` and `feature-home.yml`.

Two parts are less obvious:

- **`detektScreens` is a separate task.** Detekt 1.23.8 allows only one set of forbidden imports per run, and features
  already use theirs for the layer rules. It runs automatically after `detekt` in each feature module, even if `detekt`
  fails, so neither hides the other's findings.
- **`androidTest` is added by hand**, because detekt skips that folder by default.

### Changes to the default rules

| Rule | Change | Why |
|---|---|---|
| `FunctionNaming` | Ignores `@Composable` functions | Composables start with a capital letter |
| `MagicNumber` | Ignores numbers assigned to a property | The property name explains the number, as in `Color.kt` |
| `UnusedPrivateMember` | Ignores `@Preview` functions | Only Android Studio uses them |

## Common tasks

### Adding a feature

Each feature needs its own file, or detekt fails saying the path does not exist. For a feature called `detail`, copy
`feature-home.yml` to `feature-detail.yml` and change the name in the pattern:

```yaml
style:
  ForbiddenImport:
    forbiddenPatterns: 'com\.mtfuji\.sakura\.feature\.(?!detail\.).*'
```

The name must match both the module (`:feature:detail:ui`) and the package (`com.mtfuji.sakura.feature.detail`).

### Allowing an exception

Fix the code if you can. If the rule is wrong for one place, suppress it there and say why:

```kotlin
@Suppress("MagicNumber") // HTTP status codes
```

If a rule is wrong for the whole project, change it in `detekt.yml` instead.

## Limits

- It checks imports, not Gradle dependencies. An unwanted dependency in a `build.gradle.kts` is only noticed once some
  code imports from it.
- It cannot tell that a Screen uses a ViewModel from its own package, because that needs no import.
- It does not check the code in `build-logic`.
- Gradle must run on JDK 21, set in `gradle/gradle-daemon-jvm.properties`. Detekt 1.23.8 fails on JDK 25.
- Don't rely on `detektMain`. With this version it reported nothing, even for known problems.

See [the upgrade plan](../plans/detekt-2-upgrade.md) for when and how to move to detekt 2.0.
