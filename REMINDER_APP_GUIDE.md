# Building a Simple "Reminders" App in Your KMP Project

Welcome! This guide walks you — a C# dev who just learned Kotlin's `val`/`var`, data classes,
classes, `for`, `if`, `when` and null safety — through building a **simple Reminder list app with
a local database**, using exactly the project you already have (Kotlin `2.4.10`, AGP `9.0.1`,
Compose Multiplatform `1.11.1`, module layout `shared` + `androidApp`).

We'll use **Room** for the database. Why Room and not something else?
- It's annotation-based, just like attributes in C# / EF Core (`[Key]`, `[Table]` → `@Entity`, `@PrimaryKey`).
- It generates the implementation for you at compile time (like an EF Core migration / proxy),
  via an annotation processor called **KSP** (Kotlin Symbol Processing) — think of it as Kotlin's
  version of C# Source Generators.
- Modern Room (2.7+) also supports Kotlin Multiplatform, which fits your `shared` module.

---

## Part 0 — New Kotlin concepts you'll meet in this guide (with C# analogies)

You already know `val`/`var`, data classes, classes, `for`, `if`, `when`, null safety. Here is
everything **new** you'll run into, explained against C#:

| Kotlin concept | What it is | C# equivalent / analogy |
|---|---|---|
| `interface` with only abstract members | Same as C# interfaces | `interface` |
| `abstract class` | A class that can't be instantiated directly, may have partial implementation | `abstract class` |
| Annotations `@Entity`, `@Dao`, `@Database` | Metadata read by a compiler plugin (KSP) to generate code | Attributes (`[Table]`) + Source Generators |
| **KSP** (Kotlin Symbol Processing) | A compile-time code generator plugin (like Room's compiler) | Roslyn Source Generators |
| `suspend fun` | A function that can be **paused and resumed** without blocking a thread. Must be called from a coroutine or another `suspend fun` | `async`/`await` (Task-based) |
| **Coroutines** / `viewModelScope.launch { }` | A lightweight, structured way to run suspend code | `Task.Run` / `async` methods, but way cheaper (no OS thread per coroutine) |
| `Flow<T>` | A **stream** of values over time, emitted asynchronously | `IObservable<T>` (Rx) or `IAsyncEnumerable<T>` |
| `StateFlow<T>` | A `Flow` that always has a current value (like a "hot" observable state holder) | A `BehaviorSubject<T>` in Rx, or an `ObservableProperty` |
| `by` keyword (property delegation) | Delegates the getter/setter of a property to another object | Not identical in C#; closest is a wrapped property with custom getter/setter |
| `remember { ... }` (Compose) | Caches a value across UI re-renders (recompositions) | A private field that survives re-renders — no direct C# equivalent, this is a Jetpack Compose thing |
| `@Composable fun` | A function describing a piece of UI, can be re-invoked ("recomposed") automatically when state changes | Closest thing: a Blazor/WPF `RenderFragment`, or React function component if you know that |
| `data class ... .copy(field = newValue)` | Creates a **new** copy of an immutable object with one field changed | C# 9 `record` `with` expressions: `record with { Field = newValue }` |
| `expect` / `actual` | Declares something in shared code (`expect`) whose real implementation differs per platform (`actual`) — Android vs iOS vs Desktop | Similar in spirit to an interface + platform-specific implementation, but a first-class multiplatform-only language feature. Your project already uses this in `Platform.kt`! |
| Trailing lambda syntax `foo { ... }` | If the last parameter of a function is a lambda, you can write it outside the parentheses | Not really present in C#; closest is a fluent builder callback |
| Gradle Version Catalog (`libs.versions.toml`) | Central place listing dependency versions, referenced as `libs.xxx.yyy` | Similar to central `Directory.Packages.props` in NuGet central package management |
| `kotlinx.datetime.LocalDate` | A multiplatform date type (no time zone/JVM `Date` baggage) | `DateOnly` (C# 10+) |
| `@TypeConverter` (Room) | Tells Room how to store/read a type SQLite doesn't understand natively (e.g. `LocalDate` ↔ `String`) | An EF Core **Value Converter** (`HasConversion(...)`) |
| Stateless vs. stateful `@Composable` | A "stateless"/"presentational" Composable only takes data + lambdas as parameters (no ViewModel/DB); a "stateful" one owns the ViewModel and passes data down | Similar to "dumb" vs "smart" components in React, or a View vs a ViewModel+View pair |
| `@Preview` | An annotation that tells Android Studio to render a Composable in the **Preview pane** without running the whole app | Closest thing: a Storybook story, or a XAML/WPF design-time view — but live, no emulator needed |

You don't need to memorize all of this now — just refer back here whenever something in the code
below looks unfamiliar.

---

## Part 1 — Add Room + KSP to your project

### 1.1 Update `gradle/libs.versions.toml`

Open **`gradle/libs.versions.toml`** and add a `room` version, a `ksp` version, the Room
libraries, and the KSP plugin.

```toml
[versions]
# ...existing code...
kotlin = "2.4.10"
material3 = "1.11.0-alpha07"
# NEW — add these two lines:
room = "2.7.2"
ksp = "2.3.11"

[libraries]
# ...existing code...
compose-uiToolingPreview = { module = "org.jetbrains.compose.ui:ui-tooling-preview", version.ref = "composeMultiplatform" }
# NEW — add these:
room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version = "1.9.0" }

[plugins]
# ...existing code...
kotlinMultiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
# NEW — add this:
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

> ⚠️ **Important:** The KSP plugin has its own release versioning — recent releases (`2.3.x` and
> newer) are no longer suffixed with a matching Kotlin version like older ones (`2.1.20-1.0.32`)
> were. Check https://github.com/google/ksp/releases (or the Gradle Plugin Portal) for the latest
> available version; `2.3.11` is confirmed to work together with Kotlin `2.4.10` in this project.
> Same goes for the Room
> version — check https://mvnrepository.com/artifact/androidx.room/room-runtime for the latest
> stable `2.7.x`/`2.8.x` release.

### 1.2 Update `shared/build.gradle.kts`

Apply the KSP plugin and add the Room dependency to `commonMain` (shared code), plus wire the KSP
processor to the Android target.

```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp) // NEW
}

kotlin {
    android {
        // ...existing code...
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            // ...existing code...
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            // NEW:
            implementation(libs.room.runtime)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    // NEW — tells KSP to run the Room annotation processor for the Android target:
    add("kspAndroid", libs.room.compiler)
}
```

> 💡 **Why `"kspAndroid"` and not just `ksp(...)`?** Your `shared` module is a *multiplatform*
> module (it has a `kotlin { android { ... } }` block), so the KSP Gradle plugin creates one
> processor configuration **per target** (`kspAndroid`, and later `kspIosX64`, etc. if you add
> iOS). Since you currently only target Android, `kspAndroid` is enough. If Gradle complains it
> doesn't recognize `kspAndroid`, try `ksp(libs.room.compiler)` instead — that works when there's
> only a single active target.

Sync Gradle now (Android Studio will prompt you, or run the command below) before continuing.

```powershell
./gradlew.bat --stop
```

---

## Part 2 — Create the database layer (shared code)

Create a new package `com.example.myfirstkmp.data` inside
`shared/src/commonMain/kotlin/com/example/myfirstkmp/`.

### 2.1 The Entity — `Reminder.kt`

This is your "table row" — the equivalent of an EF Core entity class.

```kotlin
package com.example.myfirstkmp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val isDone: Boolean = false,
)
```

**What's new here for you:**
- `@Entity(tableName = "reminders")` — like `[Table("reminders")]` in EF Core. Room reads this
  annotation at compile time (via KSP) and generates the SQL `CREATE TABLE` statement for you.
- `@PrimaryKey(autoGenerate = true)` — like `[Key]` + an identity column in SQL Server.
- It's a `data class` (you already know these) — Room uses its properties as columns.
- Default values (`= 0`, `= false`) let you write `Reminder(title = "Buy milk")` without
  specifying `id`/`isDone` — same idea as C# optional parameters.

### 2.2 The DAO — `ReminderDao.kt`

DAO = "Data Access Object". Think of it as your **repository interface** — like an EF Core
`DbSet<Reminder>` wrapped in your own repository, except Room *generates the implementation for
you* from the annotations (no boilerplate SQL execution code to write).

```kotlin
package com.example.myfirstkmp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    // Returns a live, ever-updating stream of the reminders list.
    // Every time the table changes, this Flow automatically emits a new list.
    @Query("SELECT * FROM reminders ORDER BY id DESC")
    fun getAll(): Flow<List<Reminder>>

    @Insert
    suspend fun insert(reminder: Reminder)

    @Update
    suspend fun update(reminder: Reminder)

    @Delete
    suspend fun delete(reminder: Reminder)
}
```

**What's new here for you:**
- `interface` with **no bodies at all** — Room's KSP processor generates a real class implementing
  this interface behind the scenes (you'll never see that generated file, but it exists in
  `build/generated`).
- `suspend fun insert(...)` — marks a function as asynchronous. You can't just call `insert(...)`
  from anywhere; you must call it from a coroutine (we'll do that inside the ViewModel using
  `viewModelScope.launch { ... }`, shown in Part 3). This is Kotlin's structured version of
  `async`/`await` — it prevents blocking the UI thread while the DB writes.
- `fun getAll(): Flow<List<Reminder>>` — **not** `suspend`, and returns a `Flow` instead of a plain
  `List`. That's because it's not a one-time read; it's a subscription. Whenever the table
  changes (insert/update/delete), Room automatically emits the new list through this stream. This
  is very much like subscribing to an `IObservable<List<Reminder>>` in Rx.NET.

### 2.3 The Database — `ReminderDatabase.kt`

This is the equivalent of your EF Core `DbContext`.

```kotlin
package com.example.myfirstkmp.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Reminder::class], version = 1, exportSchema = false)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
}
```

**What's new here for you:**
- `[Reminder::class]` — `::class` is how you reference a *type* (a `KClass`) in Kotlin, similar to
  `typeof(Reminder)` in C#.
- `abstract class ... : RoomDatabase()` — abstract classes in Kotlin work like C#'s; you can't do
  `ReminderDatabase()` directly. Room's KSP processor generates a concrete subclass for you.
- `abstract fun reminderDao(): ReminderDao` — an abstract method with nobody; Room implements it
  to return the generated DAO implementation.

---

## Part 3 — Create the ViewModel (shared code)

Create `shared/src/commonMain/kotlin/com/example/myfirstkmp/RemindersViewModel.kt`.

This is roughly your **presentation/application layer** — like a C# `ViewModel` in
MVVM/WPF/Xamarin, or a controller-ish class that mediates between UI and the DAO/repository.

```kotlin
package com.example.myfirstkmp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.Reminder
import com.example.myfirstkmp.data.ReminderDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {

    // Converts the "cold" Flow from the DAO into a "hot" StateFlow that always
    // has a current value the UI can read immediately (starts as an empty list).
    val reminders: StateFlow<List<Reminder>> = dao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun addReminder(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insert(Reminder(title = title))
        }
    }

    fun toggleDone(reminder: Reminder) {
        viewModelScope.launch {
            // .copy() creates a NEW Reminder object with just `isDone` flipped —
            // like a C# 9 record "with" expression: reminder with { IsDone = !reminder.IsDone }
            dao.update(reminder.copy(isDone = !reminder.isDone))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            dao.delete(reminder)
        }
    }
}
```

**What's new here for you:**
- `class RemindersViewModel(private val dao: ReminderDao) : ViewModel()` — constructor
  parameter `dao` is stored automatically because it's declared `private val` right in the
  primary constructor (a Kotlin shortcut — no separate field + assignment needed, unlike C#).
- `ViewModel()` and `viewModelScope` come from AndroidX Lifecycle (already in your
  `libs.versions.toml` as `androidx-lifecycle-viewmodelCompose`/`runtimeCompose`, and already a
  dependency of `shared`). `viewModelScope` is a coroutine scope tied to the ViewModel's lifetime
  — it auto-cancels any running coroutine when the ViewModel is destroyed, so you never leak
  background work. Similar in spirit to a `CancellationTokenSource` disposed in `Dispose()`.
- `.launch { }` — starts a coroutine. It's how you call `suspend` functions from non-suspend
  code. Roughly: `viewModelScope.launch { dao.insert(...) }` ≈ `_ = Task.Run(async () => await
  dao.InsertAsync(...))` but structured/lifecycle-aware.
- `.stateIn(...)` — converts the Flow into a `StateFlow` that Compose can observe efficiently, and
  which always has *some* current value (`initialValue`) even before the DB responds.

---

## Part 4 — Build the Compose UI (shared code)

Replace the contents of `shared/src/commonMain/kotlin/com/example/myfirstkmp/App.kt`:

```kotlin
package com.example.myfirstkmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myfirstkmp.data.ReminderDao

@Composable
fun App(reminderDao: ReminderDao) {
    // remember { } keeps this ViewModel instance alive across recompositions
    // (i.e. it won't be recreated every time the UI redraws).
    val viewModel = remember { RemindersViewModel(reminderDao) }

    // "by" here delegates the property read to the StateFlow's current value.
    // Whenever `reminders` emits a new list, this line triggers a recomposition (UI refresh).
    val reminders by viewModel.reminders.collectAsState()

    var newTitle by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("New reminder") },
                    modifier = Modifier.fillMaxWidth(0.7f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    viewModel.addReminder(newTitle)
                    newTitle = ""
                }) {
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = reminder.isDone,
                            onCheckedChange = { viewModel.toggleDone(reminder) },
                        )
                        Text(
                            text = reminder.title,
                            modifier = Modifier.fillMaxWidth(0.7f),
                        )
                        TextButton(onClick = { viewModel.deleteReminder(reminder) }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}
```

**What's new here for you:**
- `App` now takes a parameter `reminderDao: ReminderDao` — the DB will be created on the Android
  side and handed in, keeping this shared code Android/iOS/Desktop-agnostic (it only depends on
  the `ReminderDao` interface, not on Room's `Context`/platform bits).
- `var newTitle by remember { mutableStateOf("") }` — this is Compose's version of "state" in a
  UI component. `mutableStateOf("")` creates an observable box holding a `String`; `by` lets you
  read/write it like a normal `var`, and any Composable reading it re-renders automatically when
  it changes. Closest analog: an `INotifyPropertyChanged` backed property, but built into the
  language via delegation.
- `items(reminders, key = { it.id })` — like a C# `foreach`, but declarative: it tells Compose how
  to render each item in the list, and the `key` helps it efficiently diff the list on updates
  (similar to React/Blazor "key" props).

---

## Part 5 — Wire up the database in `androidApp`

The actual database *instance* needs an Android `Context`, so we create it in `androidApp` (which
is a plain Android module) and pass the DAO down into the shared `App` composable.

Update `androidApp/src/main/kotlin/com/example/myfirstkmp/MainActivity.kt`:

```kotlin
package com.example.myfirstkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.example.myfirstkmp.data.ReminderDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            context = applicationContext,
            klass = ReminderDatabase::class.java,
            name = "reminders.db",
        ).build()

        setContent {
            App(reminderDao = database.reminderDao())
        }
    }
}
```

> Note: I removed the old `AppAndroidPreview` `@Preview` function, because `App()` now requires a
> real `ReminderDao` and can't be trivially previewed without one. You can always re-add a preview
> later using an in-memory Room database (`Room.inMemoryDatabaseBuilder(...)`) if you want live
> previews in Android Studio.

Also add the Room runtime as a regular dependency in `androidApp/build.gradle.kts` (needed
because `Room.databaseBuilder(...)` — the Android-specific builder — lives in an
Android-only artifact):

```kotlin
dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.room.runtime) // NEW

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}
```

---

## Part 6 — Add a description and a due date to `Reminder`

Right now a `Reminder` only has a `title`. Let's add a free-text `description` and an optional
`dueDate`. For the date, we'll use **`kotlinx-datetime`** — the official Kotlin Multiplatform date
library (works identically on Android, iOS, Desktop — unlike `java.time` or `java.util.Date`,
which aren't available/idiomatic everywhere in KMP).

### 6.1 Add the `kotlinx-datetime` dependency

`gradle/libs.versions.toml`:

```toml
[versions]
# ...existing code...
room = "2.7.2"
ksp = "2.3.11"
# NEW:
kotlinxDatetime = "0.8.0"

[libraries]
# ...existing code...
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version = "1.9.0" }
# NEW:
kotlinx-datetime = { module = "org.jetbrains.kotlinx:kotlinx-datetime", version.ref = "kotlinxDatetime" }
```

`shared/build.gradle.kts`:

```kotlin
commonMain.dependencies {
    // ...existing code...
    implementation(libs.room.runtime)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime) // NEW
}
```

### 6.2 Update the `Reminder` entity

```kotlin
package com.example.myfirstkmp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate? = null,
    val isDone: Boolean = false,
)
```

**What's new here for you:**
- `val dueDate: LocalDate? = null` — the `?` makes it nullable (you already know this from null
  safety!), used here because a due date is *optional* — a reminder without one is perfectly
  valid. This is exactly the kind of case Kotlin's null safety was designed for: the compiler
  forces you to handle the "no date" case everywhere you use `dueDate`, instead of risking a
  `NullReferenceException` at runtime like an unchecked C# reference would.

### 6.3 Teach Room how to store a `LocalDate` — `Converters.kt`

SQLite only understands a handful of primitive column types (`TEXT`, `INTEGER`, `REAL`, `BLOB`).
It has no idea what a `LocalDate` is, so we need to tell Room how to convert one to something it
*can* store, and back. Create
`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/Converters.kt`:

```kotlin
package com.example.myfirstkmp.data

import androidx.room.TypeConverter
import kotlinx.datetime.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString() // e.g. "2026-08-10"

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }
}
```

**What's new here for you:**
- `@TypeConverter` — exactly like an EF Core **value converter**: a pair of functions Room calls
  automatically whenever it reads/writes a `LocalDate` column. You never call these functions
  yourself.
- `date?.let { ... }` — `?.` ("safe call") only proceeds if `date` isn't null; `let { }` here gives
  you a non-null `it` inside the block. Together, `value?.let { LocalDate.parse(it) }` reads as:
  "if `value` isn't null, parse it into a `LocalDate`; otherwise, the whole expression is `null`."
  This is a very common Kotlin idiom you'll see everywhere — it's like C#'s `value is null ? null
  : LocalDate.Parse(value)`, but composable and chainable.

Now register the converters on the database — update `ReminderDatabase.kt`:

```kotlin
package com.example.myfirstkmp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Reminder::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
}
```

### 6.4 Update the ViewModel to accept the new fields

`RemindersViewModel.kt`:

```kotlin
fun addReminder(title: String, description: String, dueDate: LocalDate?) {
    if (title.isBlank()) return
    viewModelScope.launch {
        dao.insert(
            Reminder(
                title = title,
                description = description,
                dueDate = dueDate,
            )
        )
    }
}
```

(Add `import kotlinx.datetime.LocalDate` at the top.)

### 6.5 Update the UI form and list row

In `App.kt`, add two more pieces of form state and two more fields, then show the extra info in
each row:

```kotlin
var newTitle by remember { mutableStateOf("") }
var newDescription by remember { mutableStateOf("") }
var newDueDateText by remember { mutableStateOf("") } // user types "2026-08-10"

// ...inside the "Add" Button onClick:
Button(onClick = {
    val parsedDate = newDueDateText.trim().takeIf { it.isNotEmpty() }?.let { text ->
        runCatching { LocalDate.parse(text) }.getOrNull()
    }
    viewModel.addReminder(newTitle, newDescription, parsedDate)
    newTitle = ""
    newDescription = ""
    newDueDateText = ""
}) {
    Text("Add")
}

// ...and add extra TextFields above/below the title field:
TextField(
    value = newDescription,
    onValueChange = { newDescription = it },
    label = { Text("Description") },
)
TextField(
    value = newDueDateText,
    onValueChange = { newDueDateText = it },
    label = { Text("Due date (YYYY-MM-DD, optional)") },
)

// ...and in the reminder row, show description/date under the title:
Column(modifier = Modifier.weight(1f)) {
    Text(reminder.title)
    if (reminder.description.isNotBlank()) {
        Text(reminder.description, style = MaterialTheme.typography.bodySmall)
    }
    reminder.dueDate?.let { date ->
        Text("Due: $date", style = MaterialTheme.typography.bodySmall)
    }
}
```

**What's new here for you:**
- `runCatching { ... }.getOrNull()` — Kotlin's structured alternative to `try`/`catch` as an
  *expression*. `runCatching { LocalDate.parse(text) }` returns a `Result<LocalDate>` that is
  either success or failure; `.getOrNull()` unwraps it to the value or `null` if parsing threw.
  Roughly equivalent to a C# helper like:
  ```csharp
  LocalDate? parsedDate = null;
  try { parsedDate = LocalDate.Parse(text); } catch { /* ignored */ }
  ```
  but as a single expression instead of a statement block.
- `text.trim().takeIf { it.isNotEmpty() }` — `takeIf { }` returns the value itself if the
  condition is true, or `null` otherwise. Combined with `?.let { }`, this whole chain reads as:
  "if there's non-blank text, try to parse it as a date; if not, there's no due date." No
  `if`/`else` needed.

Full section 4 code listing above (Part 4) should now include these extra fields — the guide keeps
the base version there for simplicity; apply these deltas on top of it.

### 6.6 ⚠️ Bump the database version (or the app will crash on launch!)

You just changed the **shape** of the `reminders` table (added `description`/`dueDate` columns).
If you already ran the app once *before* making this change, there's an old `reminders.db` file
sitting on your emulator/device with the *old* table shape. Room fingerprints the schema and
checks it on every app launch — if your code's schema no longer matches the file on disk, Room
throws and your app **crashes immediately on open**:

```
java.lang.IllegalStateException: Room cannot verify the data integrity. Looks like you've
changed schema but forgot to update the version number. Expected identity hash: ..., found: ...
```

This is the Room equivalent of running your app against a database that's missing a pending EF
Core migration. Fix it in two places:

1. Bump the version in `ReminderDatabase.kt`:

   ```kotlin
   @Database(entities = [Reminder::class], version = 2, exportSchema = false) // was version = 1
   @TypeConverters(Converters::class)
   abstract class ReminderDatabase : RoomDatabase() {
       abstract fun reminderDao(): ReminderDao
   }
   ```

2. Tell Room what to do when it sees an old version with no matching `Migration` — in
   `MainActivity.kt`:

   ```kotlin
   val database = Room.databaseBuilder(
       context = applicationContext,
       klass = ReminderDatabase::class.java,
       name = "reminders.db",
   )
       // While learning/prototyping: if the schema changed and there's no real Migration,
       // just drop and recreate the tables instead of crashing. This WIPES existing data on
       // a schema change - fine here, but NOT what a real app with data you care about would
       // do (there you'd write a proper Migration to preserve rows across the upgrade).
       .fallbackToDestructiveMigration(dropAllTables = true)
       .build()
   ```

**What's new here for you:**
- `version` — like an EF Core migration id, bumped by *you* every time the entity shape changes.
- `.fallbackToDestructiveMigration(dropAllTables = true)` — the "just drop and recreate" escape
  hatch, roughly like deleting your local dev DB and re-running `dotnet ef database update` from
  scratch instead of writing an incremental migration. Perfectly fine while learning/prototyping;
  for a real app you'd instead write a Room `Migration(1, 2) { connection -> /* ALTER TABLE ... */ }`
  that preserves existing rows.
- Every time you touch `Reminder`'s properties again in the future, remember to repeat this step
  (bump `version`, one more than the last).

---

## Part 7 — Split the UI so you get **live `@Preview`**

Right now `App(reminderDao: ReminderDao)` needs a *real* Room database to even render — which
means every time you tweak a `Text` color or a `Spacer` size, you have to build + deploy + wait for
an emulator. That's slow and is *not* how Compose is meant to be used.

The fix: separate your UI into two layers, a pattern you'll use constantly in Compose:

1. A **stateless / "presentational" Composable** — takes plain data and lambda callbacks as
   parameters. It has *zero* knowledge of `ReminderDao`, `RemindersViewModel`, or Room. This is the
   one we preview.
2. A **stateful "screen" Composable** (`App`) — owns the `ViewModel`, collects the `StateFlow`,
   and simply forwards data + callbacks down to the presentational one.

### 7.1 Extract `ReminderScreen` — the stateless part

Create `shared/src/commonMain/kotlin/com/example/myfirstkmp/ReminderScreen.kt`:

```kotlin
package com.example.myfirstkmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstkmp.data.Reminder

@Composable
fun ReminderScreen(
    reminders: List<Reminder>,
    newTitle: String,
    newDescription: String,
    newDueDateText: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDueDateTextChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onToggle: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
) {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(16.dp)
        ) {
            TextField(
                value = newTitle,
                onValueChange = onTitleChange,
                label = { Text("New reminder") },
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                value = newDescription,
                onValueChange = onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newDueDateText,
                    onValueChange = onDueDateTextChange,
                    label = { Text("Due date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(0.7f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onAddClick) {
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = reminder.isDone,
                            onCheckedChange = { onToggle(reminder) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reminder.title)
                            if (reminder.description.isNotBlank()) {
                                Text(reminder.description, style = MaterialTheme.typography.bodySmall)
                            }
                            reminder.dueDate?.let { date ->
                                Text("Due: $date", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        TextButton(onClick = { onDelete(reminder) }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

// ---- Live preview, with fake in-memory data — no database, no emulator needed ----
@Preview
@Composable
private fun ReminderScreenPreview() {
    ReminderScreen(
        reminders = listOf(
            Reminder(id = 1, title = "Buy milk", description = "2% please", isDone = false),
            Reminder(id = 2, title = "Pay rent", description = "", isDone = true),
        ),
        newTitle = "",
        newDescription = "",
        newDueDateText = "",
        onTitleChange = {},
        onDescriptionChange = {},
        onDueDateTextChange = {},
        onAddClick = {},
        onToggle = {},
        onDelete = {},
    )
}
```

### 7.2 Slim down `App` — the stateful part

`App.kt` now becomes tiny; it just wires the ViewModel's state and callbacks into
`ReminderScreen`:

```kotlin
package com.example.myfirstkmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myfirstkmp.data.Reminder
import com.example.myfirstkmp.data.ReminderDao
import kotlinx.datetime.LocalDate

@Composable
fun App(reminderDao: ReminderDao) {
    val viewModel = remember { RemindersViewModel(reminderDao) }
    val reminders by viewModel.reminders.collectAsState()

    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newDueDateText by remember { mutableStateOf("") }

    ReminderScreen(
        reminders = reminders,
        newTitle = newTitle,
        newDescription = newDescription,
        newDueDateText = newDueDateText,
        onTitleChange = { newTitle = it },
        onDescriptionChange = { newDescription = it },
        onDueDateTextChange = { newDueDateText = it },
        onAddClick = {
            val parsedDate = newDueDateText.trim().takeIf { it.isNotEmpty() }?.let { text ->
                runCatching { LocalDate.parse(text) }.getOrNull()
            }
            viewModel.addReminder(newTitle, newDescription, parsedDate)
            newTitle = ""
            newDescription = ""
            newDueDateText = ""
        },
        onToggle = { reminder -> viewModel.toggleDone(reminder) },
        onDelete = { reminder -> viewModel.deleteReminder(reminder) },
    )
}
```

### 7.3 Open the live preview in Android Studio

1. Open `ReminderScreen.kt`.
2. In the top-right of the editor, click the **Split** (or **Design**) view button — you'll see
   your UI rendered next to the code.
3. Change anything in `ReminderScreenPreview()` (or in `ReminderScreen` itself, e.g. a color,
   padding, or the fake sample list) and the preview **re-renders automatically** within a second
   or two, no build/emulator needed.
4. For a fully interactive preview (click checkboxes, type in fields, etc.), click the little
   **▶ "Interactive Mode"** icon in the top-left corner of the preview pane.
5. You can also enable **Live Edit** (Settings ▸ Editor ▸ Compose ▸ Live Edit) to push code changes
   straight to a *running* emulator/device without a full rebuild — useful once you're testing the
   real, database-backed `App` too.

> 💡 Why did we bother splitting `App` into two functions instead of just adding an `@Preview` on
> `App` itself? Because `App` needs a real `ReminderDao`, which needs a real Room database, which
> needs an Android `Context` — none of which exist at preview time. `ReminderScreen` needs *none*
> of that: it's pure data in, events out. This "stateless UI + stateful wrapper" split is standard
> Compose architecture, not just a preview trick — it also makes `ReminderScreen` trivially unit
> testable later.

---

## Part 8 — Build & run

From the project root in PowerShell:

```powershell
./gradlew.bat :androidApp:assembleDebug
```

Then run the app on an emulator/device from Android Studio as usual (Run ▶ on `androidApp`).

You should see a text field + "Add" button, and a list of reminders with checkboxes and delete
buttons — all persisted in a real SQLite database file (`reminders.db`) inside the app's private
storage, surviving app restarts.

---

## Troubleshooting

- **`Unresolved reference: kspAndroid`** → your Gradle/KSP plugin versions might not have
  registered the per-target configuration yet. Try replacing `add("kspAndroid",
  libs.room.compiler)` with just `dependencies { ksp(libs.room.compiler) }` at the top level of
  `shared/build.gradle.kts`.
- **`Plugin [id: 'com.google.devtools.ksp', version: '...'] was not found`** → the version string
  you used doesn't exist. Recent KSP releases (`2.3.x`+) dropped the old
  `<kotlinVersion>-<kspRevision>` naming scheme and are versioned independently now. Check
  https://github.com/google/ksp/releases for the latest real version number.
- **Everything shows red/"Unresolved reference 'room'" in the IDE, but the project used to
  build fine** → this is almost always a **stale IDE cache**, not a real compile error. After
  editing `libs.versions.toml` or any `build.gradle.kts`, do **File ▸ Sync Project with Gradle
  Files** (the elephant icon / bell notification) in Android Studio. You can also verify the real
  state any time from a terminal with `./gradlew.bat :androidApp:assembleDebug` — if that
  succeeds, the code is fine and only the IDE needs to catch up.
- **`Cannot find implementation for ReminderDatabase`** → KSP didn't run. Do
  *Build > Clean Project* then *Build > Rebuild Project*, and make sure the `ksp` plugin is
  applied in `shared/build.gradle.kts` and `add("kspAndroid", libs.room.compiler)` is present.
- **Room version doesn't exist** → open
  https://mvnrepository.com/artifact/androidx.room/room-runtime, pick the latest stable version,
  and update `room = "..."` in `libs.versions.toml`.
- **`JAVA_HOME is not set` when running `gradlew` from a plain terminal** → Android Studio bundles
  its own JDK and doesn't need this, but a raw PowerShell/terminal does. Point it at Android
  Studio's bundled JBR, e.g.:
  `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`.
- **Warning: "Schema export directory was not provided..."** → harmless, but to silence it either
  pass `exportSchema = false` to `@Database(...)` (what we did above) or apply the Room Gradle
  plugin and configure `room.schemaLocation`.
- **`Unresolved reference 'LocalDate'` / `'parse'`** → make sure you added the
  `kotlinx-datetime` dependency to `commonMain.dependencies` in `shared/build.gradle.kts` (Part 6)
  and re-synced Gradle.
- **`Cannot figure out how to save this field into database`** → Room error meaning it hit a type
  it doesn't know how to store (e.g. you added a new non-primitive field but forgot a
  `@TypeConverter`, or forgot `@TypeConverters(Converters::class)` on `ReminderDatabase`).
- **App crashes immediately on launch with `Room cannot verify the data integrity... forgot to
  update the version number`** → you changed `Reminder`'s columns without bumping
  `@Database(..., version = ...)`, and an old database file with the previous schema already
  exists on the device/emulator. See Part 6.6 above: bump the `version` number and add
  `.fallbackToDestructiveMigration(dropAllTables = true)` to `Room.databaseBuilder(...)` in
  `MainActivity.kt`. (Alternative quick fix without code changes: uninstall the app from the
  emulator/device — `Settings ▸ Apps ▸ MyFirstKMP ▸ Uninstall`, or `adb uninstall
  com.example.myfirstkmp` — which deletes the old database file too.)
- **Preview pane shows "Render problem" or stays blank** → click the little refresh icon in the
  preview toolbar, or *Build ▸ Clean Project* once. Also double-check the `@Preview` function
  itself takes **no parameters** (ours, `ReminderScreenPreview()`, doesn't — it hardcodes the fake
  data and no-op lambdas itself).

---

## What to learn next (natural follow-ups)

1. **`sealed class` / `sealed interface`** — great for modeling UI state (Loading/Success/Error),
   similar to a C# discriminated union pattern (or `OneOf<T>`).
2. **Extension functions** (`fun Reminder.isOverdue(): Boolean`) — add behavior to existing
   classes without inheritance, unlike C# extension methods this works on any type including your
   own data classes very idiomatically in Kotlin.
3. **`expect`/`actual`** (you already have one example in `Platform.kt`!) — once you want an iOS
   or Desktop target, you'll write `expect fun getDatabaseBuilder(): RoomDatabase.Builder<ReminderDatabase>`
   in `commonMain` and provide an `actual` per platform, instead of building the DB only in
   `androidApp` like we did here.
4. **Scope functions** `let`, `apply`, `also`, `run`, `with` — small but very idiomatic Kotlin
   tools you'll see everywhere in sample code and libraries.

---

## Part 9 — Suggested Features & Full Implementation Guide

You've built a working Reminders app! Here are **12 new features** organized by difficulty, each with complete implementation code. Pick one to learn next.

### Feature Matrix

| # | Feature | Difficulty | Teaches | Effort | Start Here? |
|---|---------|-----------|---------|--------|------------|
| 1 | **Edit existing reminder** | ⭐ Beginner | State restoration, DAO `@Update` | 30 min | ✓ YES |
| 2 | **Priority levels (enum)** | ⭐ Beginner | Enums in Room, `ORDER BY` | 20 min | ✓ YES |
| 3 | **Export reminders to CSV** | ⭐ Beginner | File I/O, string building, sequences | 25 min | ✓ YES |
| 4 | **Search/filter reminders** | ⭐⭐ Intermediate | Room `@Query WHERE`, reactive filtering | 40 min | ✓ YES |
| 5 | **Dark theme toggle** | ⭐⭐ Intermediate | Material3 theming, `remember` state | 35 min | ✓ YES |
| 6 | **Separate form page (Navigation)** | ⭐⭐ Intermediate | Jetpack Navigation, sealed class routing | 60 min | ✓ YES |
| 7 | **Settings screen** | ⭐⭐ Intermediate | DataStore, Flow-based preferences | 45 min | Later |
| 8 | **Reminder categories** | ⭐⭐ Intermediate | Database relationships, foreign keys, JOIN | 50 min | Later |
| 9 | **Recurring reminders** | ⭐⭐ Intermediate | Date arithmetic, cron-like logic | 45 min | Later |
| 10 | **Notifications on due date** | ⭐⭐⭐ Advanced | WorkManager, Android background tasks | 90 min | Later |
| 11 | **Undo/redo** | ⭐⭐⭐ Advanced | State machines, command pattern | 75 min | Later |
| 12 | **Swipe-to-delete gesture** | ⭐⭐⭐ Advanced | Compose gestures, animations | 60 min | Later |

---

## Feature 1: Edit Existing Reminder ⭐ Beginner

**What it teaches:** DAO `@Update`, form state restoration, reusing UI for create vs. edit

**C# equivalent:** EF Core `DbSet<T>.Update()`, form binding to existing model

**Steps:**

### 1.1 Add `@Update` method to ReminderDao

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/ReminderDao.kt`:

```kotlin
@Dao
interface ReminderDao {
    // ...existing code...
    
    // NEW: Get a single reminder by ID
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): Reminder?
    
    @Update
    suspend fun updateReminder(reminder: Reminder)
}
```

### 1.2 Add edit function to ViewModel

`shared/src/commonMain/kotlin/com/example/myfirstkmp/RemindersViewModel.kt`:

```kotlin
class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {
    // ...existing code...
    
    fun editReminder(reminderId: Long, newTitle: String, newDescription: String, newDueDate: LocalDate?) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            val reminder = dao.getById(reminderId) ?: return@launch
            dao.updateReminder(
                reminder.copy(
                    title = newTitle,
                    description = newDescription,
                    dueDate = newDueDate
                )
            )
        }
    }
}
```

### 1.3 Update UI to show edit button and load reminder data

In `App.kt`, add edit state and add an "Edit" button to each list item:

```kotlin
var editingReminderId by remember { mutableStateOf<Long?>(null) }
var editTitle by remember { mutableStateOf("") }
var editDescription by remember { mutableStateOf("") }
var editDueDateText by remember { mutableStateOf("") }

// In the list item Row, add:
TextButton(onClick = {
    editingReminderId = reminder.id
    editTitle = reminder.title
    editDescription = reminder.description
    editDueDateText = reminder.dueDate?.toString() ?: ""
}) {
    Text("Edit")
}

// And add an "Update" button when editingReminderId != null:
if (editingReminderId != null) {
    Button(onClick = {
        val parsedDate = editDueDateText.takeIf { it.isNotEmpty() }?.let { 
            runCatching { LocalDate.parse(it) }.getOrNull() 
        }
        viewModel.editReminder(editingReminderId!!, editTitle, editDescription, parsedDate)
        editingReminderId = null
        editTitle = ""
        editDescription = ""
        editDueDateText = ""
    }) {
        Text("Save")
    }
}
```

**C# analogy:** This is like loading an existing model in ASP.NET MVC, populating a form with its values, and then calling `DbSet.Update(model)` to save changes.

---

## Feature 2: Priority Levels (Enum) ⭐ Beginner

**What it teaches:** Enums in Room entities, ORDER BY with enum columns

**C# equivalent:** `enum Priority` in an EF Core model, sorting by `OrderBy(r => r.Priority)`

### 2.1 Add Priority enum and field to Reminder

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/Reminder.kt`:

```kotlin
enum class ReminderPriority {
    LOW, MEDIUM, HIGH
}

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate? = null,
    val isDone: Boolean = false,
    val priority: ReminderPriority = ReminderPriority.MEDIUM,  // NEW
)
```

### 2.2 Update DAO to sort by priority

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/ReminderDao.kt`:

```kotlin
@Dao
interface ReminderDao {
    // NEW: Get reminders sorted by priority (HIGH first), then by date
    @Query("""
        SELECT * FROM reminders 
        ORDER BY 
            CASE priority 
                WHEN 'HIGH' THEN 1 
                WHEN 'MEDIUM' THEN 2 
                WHEN 'LOW' THEN 3 
            END,
            dueDate ASC
    """)
    fun getAllReminders(): Flow<List<Reminder>>
    
    // ...rest unchanged...
}
```

### 2.3 Add priority picker to form

In `App.kt`:

```kotlin
var newPriority by remember { mutableStateOf(ReminderPriority.MEDIUM) }

// In the form:
Row {
    Text("Priority: ")
    ReminderPriority.values().forEach { priority ->
        Button(
            onClick = { newPriority = priority },
            modifier = Modifier.padding(4.dp),
            enabled = newPriority != priority
        ) {
            Text(priority.name)
        }
    }
}

// When adding:
viewModel.addReminder(newTitle, newDescription, parsedDate, newPriority)
```

### 2.4 Update ViewModel

`RemindersViewModel.kt`:

```kotlin
fun addReminder(
    title: String, 
    description: String, 
    dueDate: LocalDate?,
    priority: ReminderPriority = ReminderPriority.MEDIUM  // NEW param
) {
    if (title.isBlank()) return
    viewModelScope.launch {
        dao.insertReminder(
            Reminder(
                title = title,
                description = description,
                dueDate = dueDate,
                priority = priority  // NEW
            )
        )
    }
}
```

**C# analogy:** Using an `enum Priority { Low, Medium, High }` in EF Core and sorting with `OrderBy(r => r.Priority).ThenBy(r => r.DueDate)`.

---

## Feature 3: Export to CSV ⭐ Beginner

**What it teaches:** File I/O, string formatting, Kotlin sequences

**C# equivalent:** Writing a CSV file with `File.WriteAllText()` and `StringBuilder`

### 3.1 Add export function to ViewModel

`RemindersViewModel.kt`:

```kotlin
fun generateCsv(remindersList: List<Reminder>): String {
    val csv = StringBuilder()
    csv.append("id,title,description,dueDate,isDone,priority\n")
    
    remindersList.forEach { reminder ->
        csv.append("${reminder.id},")
        csv.append("\"${reminder.title.replace("\"", "\"\"")}\",")  // Escape quotes
        csv.append("\"${reminder.description.replace("\"", "\"\"")}\",")
        csv.append("${reminder.dueDate ?: ""},")
        csv.append("${reminder.isDone},")
        csv.append("${reminder.priority}\n")
    }
    
    return csv.toString()
}
```

### 3.2 Add export button to UI

In `App.kt`:

```kotlin
Button(onClick = {
    val csv = viewModel.generateCsv(reminders)
    // In a real app, you'd write to file or share via Intent
    // For now, just log it:
    android.util.Log.d("EXPORT", csv)
    // Or show in a Toast/dialog
}) {
    Text("Export to CSV")
}
```

### 3.3 To actually write to a file (Android-specific)

In `androidApp/src/main/kotlin/com/example/myfirstkmp/MainActivity.kt`:

```kotlin
private fun saveRemindersToFile(context: Context, csv: String) {
    val fileName = "reminders_${System.currentTimeMillis()}.csv"
    val file = File(context.getExternalFilesDir(null), fileName)
    file.writeText(csv)
    // Now the file is at: /storage/emulated/0/Android/data/com.example.myfirstkmp/files/reminders_*.csv
}
```

**C# analogy:** Using `StringBuilder` to build a CSV string, then `File.WriteAllText(path, csv)` to write it to disk, just like exporting data in a WPF app.

---

## Feature 4: Search/Filter Reminders ⭐⭐ Intermediate

**What it teaches:** Room `@Query` with WHERE, reactive filtering with Flow

**C# equivalent:** LINQ `.Where()`, `IObservable<>.Where()` for reactive filtering

### 4.1 Add search DAO methods

`ReminderDao.kt`:

```kotlin
@Dao
interface ReminderDao {
    // ...existing...
    
    // NEW: Filter by title (case-insensitive)
    @Query("SELECT * FROM reminders WHERE title LIKE '%' || :query || '%' ORDER BY id DESC")
    fun searchByTitle(query: String): Flow<List<Reminder>>
    
    // NEW: Filter by priority
    @Query("SELECT * FROM reminders WHERE priority = :priority ORDER BY dueDate ASC")
    fun filterByPriority(priority: String): Flow<List<Reminder>>
    
    // NEW: Get only overdue reminders
    @Query("SELECT * FROM reminders WHERE dueDate < :today AND isDone = 0 ORDER BY dueDate ASC")
    fun getOverdue(today: LocalDate): Flow<List<Reminder>>
}
```

### 4.2 Add search state to ViewModel

`RemindersViewModel.kt`:

```kotlin
class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {
    // State for search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    
    // Dynamic reminders: when search query changes, show filtered results
    val reminders: StateFlow<List<Reminder>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                dao.getAllReminders()
            } else {
                dao.searchByTitle(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
```

### 4.3 Add search UI

In `App.kt`:

```kotlin
var searchQuery by remember { mutableStateOf("") }

// Add a search TextField at the top:
TextField(
    value = searchQuery,
    onValueChange = { newQuery ->
        searchQuery = newQuery
        viewModel.updateSearchQuery(newQuery)
    },
    label = { Text("Search reminders...") },
    modifier = Modifier.fillMaxWidth(),
    trailingIcon = {
        if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { 
                searchQuery = ""
                viewModel.updateSearchQuery("")
            }) {
                Text("✕")
            }
        }
    }
)
```

**C# analogy:** Using `IObservable<string>` from Reactive Extensions (Rx), subscribing to search input changes with `.Where()`, then binding to a reactive collection that auto-updates as the user types.

---

## Feature 5: Dark Theme Toggle ⭐⭐ Intermediate

**What it teaches:** Material3 theming in Compose, `remember` for UI preferences

**C# equivalent:** WPF `ResourceDictionary` swapping for dark/light themes, or Material Design color schemes

### 5.1 Add dark mode state to ViewModel

`RemindersViewModel.kt`:

```kotlin
class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {
    // ...existing...
    
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode
    
    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }
}
```

### 5.2 Update App.kt to use theming

Replace the `MaterialTheme` wrapper:

```kotlin
@Composable
fun App(reminderDao: ReminderDao) {
    val viewModel = remember { RemindersViewModel(reminderDao) }
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    
    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = Color(0xFFBB86FC),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFF03DAC6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF6200EE),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFF1F1F1F)
        )
    }
    
    MaterialTheme(colorScheme = colorScheme) {
        Column {
            // Top bar with theme toggle
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Reminders")
                Button(onClick = { viewModel.toggleDarkMode() }) {
                    Text(if (isDarkMode) "☀️" else "🌙")
                }
            }
            
            // Rest of the UI...
        }
    }
}
```

**C# analogy:** Dynamically swapping `ResourceDictionary` URIs in WPF (`Application.Current.Resources.MergedDictionaries`), or using Jetpack Compose's Material3 dynamic theming (like C# UWP's `ElementTheme`).

---

## Feature 6: Separate Form Page (Navigation) ⭐⭐ Intermediate

**What it teaches:** Jetpack Navigation Compose, sealed class routing, state preservation across screens

**C# equivalent:** ASP.NET MVC routing (`/reminders/create`, `/reminders/edit/{id}`), or WPF navigation/frame

### 6.1 Add Navigation dependency to `libs.versions.toml`

```toml
[versions]
# ...existing...
navigation-compose = "2.7.7"

[libraries]
# ...existing...
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation-compose" }

[plugins]
# ...existing...
```

Then add to `shared/build.gradle.kts`:

```kotlin
commonMain.dependencies {
    // ...existing...
    implementation(libs.androidx.navigation.compose)
}
```

### 6.2 Create a sealed class for navigation routes

`shared/src/commonMain/kotlin/com/example/myfirstkmp/ReminderNavigation.kt`:

```kotlin
sealed class ReminderRoute {
    object List : ReminderRoute()
    data class EditForm(val reminderId: Long? = null) : ReminderRoute()
}
```

### 6.3 Update App to use NavHost

`App.kt`:

```kotlin
@Composable
fun App(reminderDao: ReminderDao) {
    val navController = rememberNavController()
    val viewModel = remember { RemindersViewModel(reminderDao) }
    
    MaterialTheme {
        NavHost(navController = navController, startDestination = "list") {
            composable("list") {
                ReminderListScreen(
                    viewModel = viewModel,
                    onNavigateToForm = { reminderId ->
                        navController.navigate("form/${reminderId ?: ""}")
                    }
                )
            }
            composable(
                route = "form/{reminderId}",
                arguments = listOf(navArgument("reminderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val reminderId = backStackEntry.arguments?.getString("reminderId")
                    ?.toLongOrNull()
                ReminderFormScreen(
                    viewModel = viewModel,
                    reminderId = reminderId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
```

### 6.4 Create the form screen as a separate Composable

`ReminderFormScreen.kt`:

```kotlin
@Composable
fun ReminderFormScreen(
    viewModel: RemindersViewModel,
    reminderId: Long?,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    
    // Load existing reminder if reminderId is provided
    LaunchedEffect(reminderId) {
        if (reminderId != null) {
            val reminder = viewModel.getReminder(reminderId)
            title = reminder?.title ?: ""
            description = reminder?.description ?: ""
            dueDate = reminder?.dueDate?.toString() ?: ""
        }
    }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text(if (reminderId != null) "Edit Reminder" else "New Reminder", style = MaterialTheme.typography.headlineSmall)
        
        TextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
        TextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
        TextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") })
        
        Row {
            Button(onClick = {
                val parsedDate = dueDate.takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                if (reminderId != null) {
                    viewModel.editReminder(reminderId, title, description, parsedDate)
                } else {
                    viewModel.addReminder(title, description, parsedDate)
                }
                onNavigateBack()
            }) {
                Text("Save")
            }
            Button(onClick = onNavigateBack) {
                Text("Cancel")
            }
        }
    }
}
```

**C# analogy:** Like ASP.NET MVC routing where `/reminders/list` shows a list and `/reminders/edit/5` shows an edit form, or WPF's `Frame` navigation where each route is a separate `UserControl`.

---

## Feature 7: Settings Screen ⭐⭐ Intermediate

**What it teaches:** DataStore (Kotlin's modern preferences), Flow-based configuration

**C# equivalent:** `IConfiguration` + `appsettings.json`, or `ApplicationSettings`

### 7.1 Add DataStore dependency

`gradle/libs.versions.toml`:

```toml
[libraries]
androidx-datastore-preferences = { module = "androidx.datastore:datastore-preferences", version = "1.0.0" }
```

`shared/build.gradle.kts`:

```kotlin
commonMain.dependencies {
    // ...existing...
    implementation("androidx.datastore:datastore-preferences:1.0.0")
}
```

### 7.2 Create settings manager

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/SettingsManager.kt`:

```kotlin
class SettingsManager(private val context: Context) {
    private val dataStore = context.createDataStore(name = "app_settings")
    
    companion object {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATION_ENABLED = booleanPreferencesKey("notifications_enabled")
    }
    
    val darkModeFlow: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[DARK_MODE] ?: false }
    
    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }
    
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATION_ENABLED] = enabled
        }
    }
}
```

### 7.3 Use in ViewModel

`RemindersViewModel.kt`:

```kotlin
class RemindersViewModel(
    private val dao: ReminderDao,
    private val settingsManager: SettingsManager
) : ViewModel() {
    val isDarkMode = settingsManager.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)
    
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setDarkMode(enabled)
        }
    }
}
```

**C# analogy:** Using `IConfiguration` to read settings from `appsettings.json` and `IOptionsMonitor<T>` for reactive updates, similar to how DataStore provides a reactive preferences API.

---

## Feature 8: Reminder Categories ⭐⭐ Intermediate

**What it teaches:** Database relationships (foreign keys), Room JOIN queries, one-to-many modeling

**C# equivalent:** EF Core navigation properties (`Reminder.Category`), `Include()` for eager loading

### 8.1 Create Category entity

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/Category.kt`:

```kotlin
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)
```

### 8.2 Update Reminder entity to reference Category

`Reminder.kt`:

```kotlin
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE  // Delete reminders if category is deleted
        )
    ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate? = null,
    val isDone: Boolean = false,
    val priority: ReminderPriority = ReminderPriority.MEDIUM,
    val categoryId: Long? = null  // NEW: Foreign key to Category
)
```

### 8.3 Create a DAO for categories

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/CategoryDao.kt`:

```kotlin
@Dao
interface CategoryDao {
    @Insert
    suspend fun insertCategory(category: Category)
    
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>
    
    @Delete
    suspend fun deleteCategory(category: Category)
}
```

### 8.4 Add JOIN query to get reminders with their categories

`ReminderDao.kt`:

```kotlin
@Dao
interface ReminderDao {
    // NEW: Data class for the JOIN result
    data class ReminderWithCategory(
        @Embedded val reminder: Reminder,
        @Relation(
            parentColumn = "categoryId",
            entityColumn = "id"
        )
        val category: Category?
    )
    
    @Transaction
    @Query("SELECT * FROM reminders LEFT JOIN categories ON reminders.categoryId = categories.id ORDER BY reminders.id DESC")
    fun getRemindersWithCategories(): Flow<List<ReminderWithCategory>>
}
```

### 8.5 Update database version

`ReminderDatabase.kt`:

```kotlin
@Database(
    entities = [Reminder::class, Category::class],  // NEW: Add Category
    version = 3,  // Bump version
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun categoryDao(): CategoryDao  // NEW
}
```

### 8.6 Update MainActivity

`MainActivity.kt`:

```kotlin
val database = Room.databaseBuilder(
    // ...existing...
)
    .fallbackToDestructiveMigration(dropAllTables = true)  // Still destructive for learning
    .build()
```

**C# analogy:** EF Core one-to-many relationship with `DbSet<Category>`, `DbSet<Reminder>`, navigation properties, and `.Include(r => r.Category)` for eager loading in queries.

---

## Feature 9: Recurring Reminders ⭐⭐ Intermediate

**What it teaches:** Date arithmetic with `kotlinx-datetime`, enum-based recurrence logic

**C# equivalent:** `TimeSpan`, `DateOnly.AddDays()`, or a `RecurrencePattern` enum

### 9.1 Add recurrence enum and field to Reminder

`Reminder.kt`:

```kotlin
enum class RecurrencePattern {
    NONE, DAILY, WEEKLY, MONTHLY, YEARLY
}

@Entity(tableName = "reminders")
data class Reminder(
    // ...existing fields...
    val recurrence: RecurrencePattern = RecurrencePattern.NONE  // NEW
)
```

### 9.2 Add function to calculate next occurrence

`shared/src/commonMain/kotlin/com/example/myfirstkmp/data/ReminderExtensions.kt`:

```kotlin
fun Reminder.getNextOccurrence(): LocalDate? {
    if (dueDate == null || recurrence == RecurrencePattern.NONE) return null
    
    return when (recurrence) {
        RecurrencePattern.DAILY -> dueDate.plus(DatePeriod(days = 1))
        RecurrencePattern.WEEKLY -> dueDate.plus(DatePeriod(days = 7))
        RecurrencePattern.MONTHLY -> dueDate.plus(DatePeriod(months = 1))
        RecurrencePattern.YEARLY -> dueDate.plus(DatePeriod(years = 1))
        RecurrencePattern.NONE -> null
    }
}
```

### 9.3 Auto-create next occurrence when marked done

`RemindersViewModel.kt`:

```kotlin
fun toggleDone(reminder: Reminder) {
    viewModelScope.launch {
        if (!reminder.isDone && reminder.recurrence != RecurrencePattern.NONE) {
            // Create a new reminder for next occurrence
            val nextDate = reminder.getNextOccurrence()
            if (nextDate != null) {
                dao.insertReminder(
                    reminder.copy(
                        id = 0,  // Generate new ID
                        dueDate = nextDate,
                        isDone = false
                    )
                )
            }
        }
        
        // Mark this one as done
        dao.updateReminder(reminder.copy(isDone = !reminder.isDone))
    }
}
```

**C# analogy:** Using `DateOnly.AddMonths()`, `TimeSpan`, or a library like `NodaTime` for date arithmetic, similar to calculating recurring event dates in a calendar app.

---

## Feature 10: Notifications on Due Date ⭐⭐⭐ Advanced

**What it teaches:** Android WorkManager (background tasks), triggering work at specific times, Android permissions

**C# equivalent:** Windows Task Scheduler, background services, or `BackgroundTaskBuilder` in UWP

### 10.1 Add WorkManager dependency

`gradle/libs.versions.toml`:

```toml
[libraries]
androidx-work-runtime-ktx = { module = "androidx.work:work-runtime-ktx", version = "2.8.1" }
```

`shared/build.gradle.kts`:

```kotlin
androidMain.dependencies {
    implementation("androidx.work:work-runtime-ktx:2.8.1")
}
```

### 10.2 Create a notification Worker

`androidApp/src/main/kotlin/com/example/myfirstkmp/ReminderNotificationWorker.kt`:

```kotlin
class ReminderNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val reminderId = inputData.getLong("reminderId", -1L)
        val reminderTitle = inputData.getString("title") ?: "Reminder"
        
        // Create and show notification
        val notification = NotificationCompat.Builder(applicationContext, "REMINDER_CHANNEL")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Reminder: $reminderTitle")
            .setContentText("This reminder is due today!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        
        with(NotificationManagerCompat.from(applicationContext)) {
            notify(reminderId.toInt(), notification)
        }
        
        return Result.success()
    }
}
```

### 10.3 Create notification channel (required for Android 8+)

In `MainActivity.kt`:

```kotlin
private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            "REMINDER_CHANNEL",
            "Reminders",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}
```

### 10.4 Schedule notifications when reminder is added

`RemindersViewModel.kt`:

```kotlin
fun scheduleNotification(reminder: Reminder, context: Context) {
    if (reminder.dueDate == null) return
    
    val dueDateTime = reminder.dueDate.atTime(9, 0, 0)  // Notify at 9 AM
    val delayMillis = (dueDateTime.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            - Clock.System.now().toEpochMilliseconds())
    
    val notificationWork = OneTimeWorkRequestBuilder<ReminderNotificationWorker>()
        .setInitialDelay(maxOf(0, delayMillis), TimeUnit.MILLISECONDS)
        .setInputData(workDataOf(
            "reminderId" to reminder.id,
            "title" to reminder.title
        ))
        .build()
    
    WorkManager.getInstance(context).enqueueUniqueWork(
        "reminder_${reminder.id}",
        ExistingWorkPolicy.KEEP,
        notificationWork
    )
}
```

### 10.5 Add permissions to AndroidManifest.xml

`androidApp/src/main/AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

**C# analogy:** Scheduling background tasks with `BackgroundTaskBuilder` in UWP, or using Windows `TaskScheduler`, with notifications sent via the notification service.

---

## Feature 11: Undo/Redo ⭐⭐⭐ Advanced

**What it teaches:** Command pattern, state machines, stack-based history

**C# equivalent:** Implementing `ICommand` pattern, using `Stack<T>` for undo history

### 11.1 Create a command interface

`shared/src/commonMain/kotlin/com/example/myfirstkmp/UndoRedo.kt`:

```kotlin
sealed class ReminderCommand {
    data class AddReminder(val reminder: Reminder) : ReminderCommand()
    data class DeleteReminder(val reminder: Reminder) : ReminderCommand()
    data class UpdateReminder(val oldReminder: Reminder, val newReminder: Reminder) : ReminderCommand()
}

class UndoRedoManager {
    private val undoStack = LinkedList<ReminderCommand>()
    private val redoStack = LinkedList<ReminderCommand>()
    
    fun execute(command: ReminderCommand) {
        undoStack.push(command)
        redoStack.clear()  // Clear redo when new action is taken
    }
    
    fun undo(): ReminderCommand? = undoStack.pollFirst().also { 
        if (it != null) redoStack.push(it) 
    }
    
    fun redo(): ReminderCommand? = redoStack.pollFirst().also { 
        if (it != null) undoStack.push(it) 
    }
    
    fun canUndo() = undoStack.isNotEmpty()
    fun canRedo() = redoStack.isNotEmpty()
}
```

### 11.2 Integrate into ViewModel

`RemindersViewModel.kt`:

```kotlin
class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {
    private val undoRedoManager = UndoRedoManager()
    
    val canUndo = remember { mutableStateOf(false) }
    val canRedo = remember { mutableStateOf(false) }
    
    fun addReminderWithUndo(title: String, description: String, dueDate: LocalDate?) {
        if (title.isBlank()) return
        
        val reminder = Reminder(title = title, description = description, dueDate = dueDate)
        undoRedoManager.execute(ReminderCommand.AddReminder(reminder))
        
        viewModelScope.launch {
            dao.insertReminder(reminder)
        }
        updateUndoRedoState()
    }
    
    fun undo() {
        val command = undoRedoManager.undo() ?: return
        
        viewModelScope.launch {
            when (command) {
                is ReminderCommand.AddReminder -> dao.deleteReminder(command.reminder)
                is ReminderCommand.DeleteReminder -> dao.insertReminder(command.reminder)
                is ReminderCommand.UpdateReminder -> dao.updateReminder(command.oldReminder)
            }
            updateUndoRedoState()
        }
    }
    
    fun redo() {
        val command = undoRedoManager.redo() ?: return
        
        viewModelScope.launch {
            when (command) {
                is ReminderCommand.AddReminder -> dao.insertReminder(command.reminder)
                is ReminderCommand.DeleteReminder -> dao.deleteReminder(command.reminder)
                is ReminderCommand.UpdateReminder -> dao.updateReminder(command.newReminder)
            }
            updateUndoRedoState()
        }
    }
    
    private fun updateUndoRedoState() {
        canUndo.value = undoRedoManager.canUndo()
        canRedo.value = undoRedoManager.canRedo()
    }
}
```

### 11.3 Add undo/redo buttons to UI

In `App.kt`:

```kotlin
Row {
    Button(
        onClick = { viewModel.undo() },
        enabled = canUndo
    ) {
        Text("↶ Undo")
    }
    Button(
        onClick = { viewModel.redo() },
        enabled = canRedo
    ) {
        Text("↷ Redo")
    }
}
```

**C# analogy:** Implementing the Command pattern with `ICommand`, using `Stack<T>` to track undo/redo history, similar to undo stacks in text editors like VS Code.

---

## Feature 12: Swipe-to-Delete Gesture ⭐⭐⭐ Advanced

**What it teaches:** Compose gesture detection, animations, dismissal with visual feedback

**C# equivalent:** Gesture handling in UWP/MAUI, SwipeView animations

### 12.1 Create a swipeable reminder item

`shared/src/commonMain/kotlin/com/example/myfirstkmp/SwipeableReminderItem.kt`:

```kotlin
@Composable
fun SwipeableReminderItem(
    reminder: Reminder,
    onDelete: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    val animatedOffset = animateFloatAsState(targetValue = offsetX)
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount).coerceIn(-200f, 0f)
                    },
                    onDragEnd = {
                        if (offsetX < -100f) {  // Swiped far enough
                            onDelete()
                            offsetX = 0f
                        } else {
                            offsetX = 0f
                        }
                    }
                )
            }
    ) {
        // Delete action behind the item
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color.Red),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text("Delete", color = Color.White, modifier = Modifier.padding(16.dp))
        }
        
        // The actual reminder item
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffset.value.toInt(), 0) }
                .background(MaterialTheme.colorScheme.surface)
        ) {
            content()
        }
    }
}
```

### 12.2 Use in the list

In `App.kt`, replace list item Row with:

```kotlin
LazyColumn {
    items(reminders, key = { it.id }) { reminder ->
        SwipeableReminderItem(
            reminder = reminder,
            onDelete = { viewModel.deleteReminder(reminder) },
            onToggle = { viewModel.toggleDone(reminder) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = reminder.isDone,
                    onCheckedChange = { viewModel.toggleDone(reminder) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(reminder.title)
                    if (reminder.description.isNotEmpty()) {
                        Text(reminder.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
                TextButton(onClick = { viewModel.deleteReminder(reminder) }) {
                    Text("Delete")
                }
            }
        }
    }
}
```

**C# analogy:** Using `ManipulationDelta` events in UWP, or Xamarin's `SwipeView` with gesture animations, detecting swipe gestures and animating content off-screen.

---

## Feature Implementation Path (Recommended Order)

**Week 1 (Easy wins):**
- ✅ Feature 1: Edit Reminder (30 min)
- ✅ Feature 2: Priority Levels (20 min)
- ✅ Feature 3: Export to CSV (25 min)

**Week 2 (Intermediate):**
- ⭐ Feature 4: Search/Filter (40 min) — teaches reactive Flow patterns
- ⭐ Feature 5: Dark Theme (35 min) — teaches theming
- ⭐ Feature 6: Navigation (60 min) — teaches route-based navigation

**Week 3+ (Advanced):**
- 🚀 Feature 7: Settings (45 min)
- 🚀 Feature 8: Categories (50 min) — teaches DB relationships
- 🚀 Feature 9: Recurring (45 min)
- 🚀 Feature 10: Notifications (90 min) — teaches WorkManager
- 🚀 Feature 11: Undo/Redo (75 min)
- 🚀 Feature 12: Swipe Gesture (60 min)

---

## Key Takeaways

Each feature teaches a critical Kotlin/KMP skill:

1. **Edit** → State restoration, form reuse
2. **Priority** → Enums in Room, sorting
3. **Export** → File I/O, sequences
4. **Search** → Reactive filtering with Flow
5. **Dark theme** → Material3 theming
6. **Navigation** → Multi-screen apps with sealed routes
7. **Settings** → DataStore, reactive preferences
8. **Categories** → Database relationships & JOINs
9. **Recurring** → Date arithmetic
10. **Notifications** → Background work (WorkManager)
11. **Undo/Redo** → Command pattern, state machines
12. **Swipe gesture** → Compose gestures & animations

Pick **one feature** and **build it completely end-to-end** before moving to the next. Each teaches something new, and you'll have a much richer app by the end!

---

**Happy building!** 🚀


