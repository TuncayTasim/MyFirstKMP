# Remaining Tasks to Implement

## 2. Gradle Product Flavors - won't be done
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