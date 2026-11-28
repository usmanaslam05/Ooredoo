# Ooredoo Robot App

An Android application organized into Gradle modules to keep business rules separate from data sources and the UI.

## Modules

| Module | Responsibility |
| --- | --- |
| `app` | Android application, UI, and app-level wiring. |
| `domain` | Pure Kotlin business logic, domain models, repository interfaces, and use cases. Keep Android and data-source dependencies out of this module. |
| `data` | Repository implementations and data sources, including local storage (such as Room) and remote APIs (such as Retrofit). Depends on `domain`. |

Dependency direction:

```text
app ──> domain
 │
 └────> data ──> domain
```

Keep repository contracts in `domain`; implement them in `data`. The app can connect the implementations to the domain contracts.

## Suggested package layout

```text
domain/src/main/kotlin/com/ooredoo_robot_app/domain/
├── model/
├── repository/
└── usecase/

domain/src/test/kotlin/com/ooredoo_robot_app/domain/
└── ...  # Unit tests for domain rules and use cases

data/src/main/java/com/ooredoo_robot_app/data/
├── local/
├── remote/
└── repository/

data/src/test/java/com/ooredoo_robot_app/data/
└── ...  # Unit tests for data sources and repository implementations

data/src/androidTest/java/com/ooredoo_robot_app/data/
└── ...  # Tests that require an Android device or emulator
```

Mirror production packages in test source sets. Prefer fast JVM unit tests; use instrumentation tests when behavior genuinely requires Android runtime APIs or a device.

## Local persistence

The `data` module provides a Room database and a Hilt-injected `PreferencesDataStore`. Use Preferences DataStore for small key-value settings and Room for structured, relational data. Define typed preference keys with the relevant feature and inject `PreferencesDataStore` where needed:

```kotlin
private val onboardingCompleteKey = booleanPreferencesKey("onboarding_complete")

val onboardingComplete: Flow<Boolean?> =
    preferencesDataStore.get(onboardingCompleteKey)

suspend fun markOnboardingComplete() {
    preferencesDataStore.set(onboardingCompleteKey, true)
}
```

DataStore reads are exposed as `Flow`; updates, removals, and clearing preferences are suspending operations.

## Data operation results

The `data` module defines a shared `DataResult<T>` and `DataError` in `data/core/result` for operations that need to return a success or a categorized failure. Use the same result type for remote and local operations:

```kotlin
when (val result = loadRobot()) {
    is DataResult.Success -> render(result.value)
    is DataResult.Error -> showError(result.error)
}
```

`DataError.Remote` distinguishes network, HTTP, and serialization failures; `DataError.Local` represents local storage failures. Unexpected failures can be represented as `DataError.Unknown`. Keep these data-layer types out of domain interfaces; translate them to domain-level outcomes if the domain needs to reason about failures.

## Build and test

Run Gradle tasks from the project root:

```shell
./gradlew :app:assembleDebug
./gradlew :domain:test
./gradlew :data:testDebugUnitTest
```

The app's Android instrumentation tests can be run on a connected device or emulator with:

```shell
./gradlew :app:connectedDebugAndroidTest
```
