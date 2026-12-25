# Ooredoo Robot Application

## Technology
- Kotlin
- Jetpack Compose
- Material 3
- Clean Architecture
- MVVM
- Hilt and KSP
- Coroutines and Flow
- Retrofit and OkHttp
- Room and DataStore
- WebSocket
- CSJ Robot SDK

## Architecture
- Follow existing app, domain and data modules.
- Reuse existing implementations.
- Avoid unnecessary abstraction.
- Do not introduce new dependencies without approval.

## UI Design Rules
- Use existing Ooredoo design system tokens exclusively.
- Avoid hardcoded colors, typography, spacing and dimensions.
- Support English, Arabic and RTL.
- Target portrait 1080x1920 kiosk display.
- Follow existing Compose patterns.

## Coding Rules
- Understand existing code before making changes.
- Do not modify unrelated files.
- Preserve existing functionality.
- Follow existing naming conventions.
- Keep implementations simple.
- Explain the proposed changes before implementation.

## Build
./gradlew :app:assembleDevDebug

## Workflow
- Analyze first.
- Propose a solution.
- Wait for approval.
- Implement.
- Verify the build.
- Summarize changed files.