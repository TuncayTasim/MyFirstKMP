# Remaining Tasks to Implement

## 1. Key-Value & Preference Storage (DataStore)
* **What's Missing:** In `RemindersViewModel.kt`, the `_isDarkMode` property is just a `MutableStateFlow(false)`. This means the user's theme preference is lost every time the app restarts.
* **How to Implement:** Integrate DataStore Preferences (or multiplatform-settings library) to persist user preferences. You can create a `PreferencesRepository` in `commonMain`, inject it into your `RemindersViewModel`, and read/write the `isDarkMode` Boolean. This ensures the app remembers if the user prefers dark mode between sessions.

## 2. Sealed Interfaces & Smart Casting
* **What's Missing:** Your view models (like `RemindersViewModel` and `AuthViewModel`) expose raw data types (like `List<DetailedReminder>`) directly to the UI.
* **How to Implement:** Wrap your UI state into a sealed interface. For example, create a `RemindersUiState`:
  ```kotlin
  sealed interface RemindersUiState {
      object Loading : RemindersUiState
      data class Success(val reminders: List<DetailedReminder>) : RemindersUiState
      data class Error(val message: String) : RemindersUiState
  }
  ```
  This allows your Jetpack Compose screens to use an exhaustive `when` statement to gracefully render a loading spinner, an empty state, or an error message instead of dealing with empty lists.

## 4. UI Polish & Interactivity (Motion, Haptics, Bottom Sheets)
* **What's Missing:** `AnimatedVisibility`, `LocalHapticFeedback`, and `ModalBottomSheet` are not used anywhere in the UI.
* **How to Implement:**
  * **AnimatedVisibility:** Use this in `AddReminderScreen.kt` to smoothly reveal/hide an error message if the user tries to save an empty reminder.
  * **Haptics:** In `HomeScreen.kt`, when a user triggers the `toggleDone(reminder)` action via a checkbox or swipe, use `LocalHapticFeedback.current.performHapticFeedback(...)` to give them a satisfying tactile response.
  * **ModalBottomSheet:** Instead of using an `AlertDialog` for deletions in `ArchiveScreen.kt`, consider using a `ModalBottomSheet` to ask for deletion confirmation. It's a very modern, thumb-friendly interaction pattern.

## 5. Gradle Product Flavors
* **What's Missing:** Your `androidApp/build.gradle.kts` does not define productFlavors.
* **How to Implement:** Add flavor dimensions like free and premium. The free flavor could limit the user to creating a maximum of 5 reminders, whereas the premium flavor is unrestricted. You can manage this logic dynamically depending on the active build flavor.

## 6. Networking, Serialization & Coil 3
* **What's Missing:** You are using Firebase Auth, but you don't have Ktor, kotlinx.serialization, or Coil 3 implemented for external REST APIs and image loading.
* **How to Implement:**
  * **Ktor & Serialization:** You could fetch a "Motivational Quote of the Day" from a free public REST API and display it at the top of `HomeScreen.kt`.
  * **Coil 3:** Allow users to upload a profile picture (or fetch their Google avatar via Firebase Auth) and load it asynchronously on the `SettingsScreen.kt` using Coil's `AsyncImage` composable.

## 7. Expand usage of Scope Functions
* **What's Missing:** You've successfully used `.let` and `.apply`, but `with`, `run`, and `also` are not utilized.
* **How to Implement:**
  * Use `.also` when you want to execute a side-effect without changing the object. For example, logging when a reminder is saved: `val reminder = Reminder(...).also { println("Saving: $it") }`.
  * Use `with(reminder)` in a Compose component to avoid repeating the `reminder.` prefix when mapping properties to UI texts.
