# Remaining Tasks to Implement

## 1. UI Polish & Interactivity (Motion, Haptics, Bottom Sheets)
* **What's Missing:** `AnimatedVisibility`, `LocalHapticFeedback`, and `ModalBottomSheet` are not used anywhere in the UI.
* **How to Implement:**
  * **AnimatedVisibility:** Use this in `AddReminderScreen.kt` to smoothly reveal/hide an error message if the user tries to save an empty reminder.
  * **Haptics:** In `HomeScreen.kt`, when a user triggers the `toggleDone(reminder)` action via a checkbox or swipe, use `LocalHapticFeedback.current.performHapticFeedback(...)` to give them a satisfying tactile response.
  * **ModalBottomSheet:** Instead of using an `AlertDialog` for deletions in `ArchiveScreen.kt`, consider using a `ModalBottomSheet` to ask for deletion confirmation. It's a very modern, thumb-friendly interaction pattern.

## 2. Gradle Product Flavors
* **What's Missing:** Your `androidApp/build.gradle.kts` does not define productFlavors.
* **How to Implement:** Add flavor dimensions like free and premium. The free flavor could limit the user to creating a maximum of 5 reminders, whereas the premium flavor is unrestricted. You can manage this logic dynamically depending on the active build flavor.

## 3. Networking, Serialization & Coil 3 - done
* **What's Missing:** You are using Firebase Auth, but you don't have Ktor, kotlinx.serialization, or Coil 3 implemented for external REST APIs and image loading.
* **How to Implement:**
  * **Coil 3:** Allow users to upload a profile picture (or fetch their Google avatar via Firebase Auth) and load it asynchronously on the `SettingsScreen.kt` using Coil's `AsyncImage` composable.

## 4. Expand usage of Scope Functions - done
* **What's Missing:** You've successfully used `.let` and `.apply`, but `with`, `run`, and `also` are not utilized.
* **How to Implement:**
  * Use `.also` when you want to execute a side-effect without changing the object. For example, logging when a reminder is saved: `val reminder = Reminder(...).also { println("Saving: $it") }`.