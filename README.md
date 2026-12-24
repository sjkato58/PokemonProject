# PokemonProject

An Android app that lists Pokémon from the free [PokéAPI](https://pokeapi.co). It is a small project built to grow, with
each layer and feature in its own Gradle module.

| Screen | Status |
|---|---|
| Home | Lists every Pokémon with its artwork, loading more as you scroll |
| Search | Placeholder tab, not built yet |

Built with Kotlin, Jetpack Compose, Koin, Ktor, Coil and Coroutines.

## Running the app

You need:

- **Android Studio**, with Android SDK 37 installed.
- **JDK 21.** Gradle runs on it and downloads it if it can't find a copy.
- **A device or emulator** on Android 9 (API 28) or newer, with an internet connection.

No API key is needed. Open the project in Android Studio and run `app`, or install it on a connected device with:

```bash
./gradlew :app:installDebug
```

## Checking your changes

| Command | What it does |
|---|---|
| `./gradlew check` | Runs detekt, all the unit tests and Android lint |
| `./gradlew test` | Runs all the unit tests |
| `./gradlew detekt` | Checks code style and which modules may import from which |
| `./gradlew :app:lintDebug` | Checks for Android problems |
| `./gradlew connectedDebugAndroidTest` | Runs the UI tests on a connected device or emulator |

## Finding your way around

```
app            Starts the app: navigation, bottom bar, dependency injection
feature/       One folder per feature: home, search
domain/        Models, contracts and use cases, with no Android code
data/          Gets data from the API and turns it into domain models
core/          Shared building blocks: ui, network
build-logic/   Gradle setup shared by every module
config/        Detekt rules
docs/          How things work
plans/         Work still to be done
```

Start with the [architecture guide](docs/architecture.md). It explains what each module does, follows one request from
the API to the screen, and shows how to add a feature.

- [Detekt guide](docs/detekt.md)
- [Android lint guide](docs/lint.md)
- [Plans](plans/README.md)

## Credits

Pokémon data and artwork come from [PokéAPI](https://pokeapi.co). Pokémon and Pokémon character names are trademarks of
Nintendo.
