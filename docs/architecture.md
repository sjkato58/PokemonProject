# Architecture

## The idea

The code is split into three layers:

- **UI** (`feature`) shows things and reacts to the user.
- **Domain** describes what the app does, in plain Kotlin.
- **Data** gets the information and turns it into domain models.

UI and data both depend on domain, and never on each other. So the home screen doesn't know the Pokémon come from a web
API, and adding a database would not change it.

## How the modules depend on each other

An arrow means "depends on". `:app` is left out because it depends on almost everything, in order to connect it all.

```mermaid
graph TD
    home[":feature:home:ui"] --> base[":domain:domain-base"]
    search[":feature:search:ui"] --> base
    home --> coreui[":core:ui"]
    search --> coreui
    coreui --> base
    domain[":domain:domain"] --> base
    data[":data:data"] --> database[":data:data-base"]
    data --> network[":core:network"]
    data --> base
    database --> base
    network --> base
```

[Detekt](detekt.md) checks the most important of these rules, such as features never importing from each other.

## What each module does

| Module | What it holds | Good place to start |
|---|---|---|
| `:app` | Starts the app and Koin, and owns the navigation and bottom bar | `PokemonApp.kt` |
| `:feature:home:ui` | The Pokémon list | `HomeViewModel.kt` |
| `:feature:search:ui` | The Search tab, a placeholder for now | `SearchScreen.kt` |
| `:domain:domain-base` | Models, repository and use case interfaces, and the shared `Result` and `DataError` types | `PokemonRepository.kt` |
| `:domain:domain` | The use cases themselves | `GetPokemonPageUseCaseImpl.kt` |
| `:data:data-base` | The shape of the API responses (DTOs) and the data source interfaces | `PokemonListDto.kt` |
| `:data:data` | The repository, the API calls, and the mapping to domain models | `PokemonRepositoryImpl.kt` |
| `:core:network` | The Ktor client, and `safeGet`, which turns network failures into typed errors | `SafeGet.kt` |
| `:core:ui` | The theme, `UiText`, error messages and event handling | `Theme.kt` |
| `:domain:domain-test`, `:data:data-test` | Fakes and sample data, used only by tests | `FakePokemonRepository.kt` |

### Why `-base` and `-test`?

- **`-base`** holds the interfaces and models, and the module without a suffix holds the code behind them. Features only
  see `:domain:domain-base`, so they can't depend on how something is done.
- **`-test`** holds fakes and sample data that several modules' tests can share, without them ending up in the app.

## Following one request

What happens when the app opens and the list appears:

1. `HomeRoute` gets a `HomeViewModel` from Koin. When created, it asks for the first page.
2. The ViewModel calls `GetPokemonPageUseCase`, which decides the page size (40).
3. The use case asks `PokemonRepository` for that page.
4. `PokemonRepositoryImpl` asks `PokemonRemoteDataSource`.
5. The data source calls `safeGet`, which requests `https://pokeapi.co/api/v2/pokemon` and returns either a
   `PokemonListDto` or a `DataError`.
6. The repository maps the DTO to a `PokemonPageModel`. The list response has no id or image, so the id is read from the
   end of each Pokémon's URL, and the artwork address is built from it.
7. The ViewModel turns each model into a `PokemonUi`, with a display name and number such as `Mr Mime` and `#0122`, and
   updates its `HomeState`.
8. `HomeRoute` passes the new state to `HomeScreen`, which draws it.

Scrolling near the end sends `OnListEndReached` to the ViewModel, which repeats this for the next page.

**When something fails**, no exception reaches the ViewModel for expected problems such as being offline. It gets a
`DataError` instead, and `toUiText()` turns that into a message. If the first page fails, the message replaces the list.
If a later page fails, the list stays, with a snackbar and a Retry row.

Nothing is stored on the device, so the list is fetched again each time the app starts.

## How a screen is built

Each screen follows the same pattern (MVI). `:feature:home:ui` is the full example:

| File | Job |
|---|---|
| `HomeRoute.kt` | Registers the screen for navigation, connects the ViewModel to the Screen, and handles events |
| `HomeScreen.kt` | Draws the state and reports what the user does. It never sees the ViewModel |
| `HomeViewModel.kt` | Holds the state and handles actions |
| `HomeState.kt` | Everything the screen needs to draw itself |
| `HomeAction.kt` | What the user can do, such as `OnRetryClick` |
| `HomeEvent.kt` | One-off things that aren't part of the state, such as showing a snackbar |

Data goes one way: the user does something, the Screen sends an **action**, the ViewModel updates the **state**, and the
Screen redraws. Because the Screen only needs a state and a callback, it can be previewed and tested without the rest of
the app.

## Dependency injection

Each module that provides something has its own Koin module in a `di` package, such as `pokemonDataModule` or
`homeUiModule`. They are all listed in `KoinInitializer.kt` in `:app`, which `PokemonApplication` runs at start-up.

If a class isn't listed in a Koin module, or its Koin module isn't in `KoinInitializer.kt`, the app compiles but crashes
when that class is needed.

## Gradle setup

Shared build settings are in `build-logic`, as convention plugins. A module's `build.gradle.kts` applies the ones it
needs, so most are only a few lines long.

| Plugin | Use it for |
|---|---|
| `pokemon.android-application` | `:app` only |
| `pokemon.android-feature` | A feature's UI module. Adds Compose, Koin, navigation, `:core:ui` and `:domain:domain-base` |
| `pokemon.android-library` | Any other Android module |
| `pokemon.domain-module` | Pure Kotlin modules, including `:data:data-base` and `:data:data-test` |
| `pokemon.compose`, `pokemon.koin`, `pokemon.ktor`, `pokemon.kotlinx-serialization` | Adding one of these libraries |
| `pokemon.unit-test`, `pokemon.detekt` | Nothing directly: the plugins above already include them |

All library versions, and the Android versions we support, are in `gradle/libs.versions.toml`.

## Adding a feature

Using a feature called `detail` as the example:

1. Create `feature/detail/ui` with this `build.gradle.kts`, and copy `.gitignore` from `feature/home/ui`:

   ```kotlin
   plugins {
       id("pokemon.android-feature")
   }

   android {
       namespace = "com.mtfuji.sakura.feature.detail.ui"
   }
   ```

2. Add `include(":feature:detail:ui")` to `settings.gradle.kts`.
3. Add its detekt file, `config/detekt/feature-detail.yml`. The [detekt guide](detekt.md#adding-a-feature) shows what
   goes in it.
4. Write the screen in `src/main/kotlin/com/mtfuji/sakura/feature/detail/ui`, following
   [the pattern above](#how-a-screen-is-built).
5. If it has a ViewModel, add a `detailUiModule` and list it in `KoinInitializer.kt`.
6. In `:app`, add `implementation(projects.feature.detail.ui)` to `build.gradle.kts`, and call `detailRoute()` inside
   the `NavHost` in `PokemonApp.kt`. For a new tab in the bottom bar, also add it to `TopLevelDestination.kt`.
7. Run `./gradlew check`.

If the feature needs new data, add the interfaces and models to `:domain:domain-base`, the use case to
`:domain:domain`, and the API call to `:data:data-base` and `:data:data`. The Pokémon list code shows each step.

If two features need to share something, move it to `core`, `domain` or `data`. One feature can't use another.
