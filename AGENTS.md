# Instructions for AI Agent

## Coding, Architecture & Naming Conventions

- **Architecture**: MVVM (Model-View-ViewModel) paired with the Repository pattern. ViewModels must
  expose immutable `StateFlow` to Compose UI components.
- **UI & Design**: Jetpack Compose and Material 3 design system with responsive layouts, empty
  states, and loading indicators.
- **Data Layer**: Offline-first design utilizing local SQLite database (via singleton `AppDatabase`
  and `LibraryRepository`) and Retrofit for Open Library API integration with search result caching.
- **Naming Conventions**:
    - Composables and Classes use `PascalCase` (e.g., `LibraryTab`, `LibraryViewModel`).
    - Functions, parameters, and properties use `camelCase` (e.g., `updateShelf`, `searchQuery`).

## Testing Instructions

To test the application behavior and verify builds:

- Run unit tests: `./gradlew test`
- Run instrumented UI tests: `./gradlew connectedAndroidTest`
- Assemble debug build: `./gradlew assembleDebug`
