# Implementation Plan — Calorie Tracker ("AndroidFinal")

## Context

This is a greenfield university final project (package `hr.algebra.androidfinal`, app `AndroidFinal`) for an
Android course at Algebra. The grade is an **oral defense** against six learning outcomes (I1–I6), each with a
*minimal* and a *desired* tier. The brief is a simplified calorie tracker (stripped‑down MyFitnessPal): onboarding
that computes a daily calorie target from Mifflin‑St Jeor BMR → TDEE → goal adjustment, a dashboard with a
calories‑consumed‑vs‑target ring, food logging (manual + real foods from a public API), local persistence, a
midnight rollover, and a "you haven't logged food" reminder notification.

The whole point of the architecture is that **every component must map onto a graded outcome you can defend out
loud**. So the plan deliberately favors mechanisms the grader explicitly asks to see (SQLiteOpenHelper over Room,
ContentResolver over a direct DAO call for FoodLog, Handler/Looper over coroutines for networking, manual
FragmentManager over the Navigation Component) even when a "more modern" alternative exists. Those trade‑offs are
called out per phase and summarized in the **Defense Notes** appendix.

**Locked decisions:**
- **REST API:** Open Food Facts (free, no API key, per‑100g nutriments).
- **Async/networking:** `HttpURLConnection` on a `HandlerThread` (background `Looper`), results delivered to the
  UI via `Handler(Looper.getMainLooper())`. This *is* the I5 Handler/Looper demonstration — no Retrofit, no Gson,
  no coroutines, so the threading story stays single and defensible. JSON is parsed with the built‑in `org.json`.
- **Navigation:** Material `DrawerLayout` + `NavigationView`, fragments swapped via `FragmentManager` transactions
  with explicit `addToBackStack` — so static/dynamic fragments and back‑stack handling are visible.
- **UI binding:** **View Binding** (enabled in Gradle; no Data Binding — simpler, Google‑recommended, no `<layout>`
  wrappers). All UI is XML in `res/layout/` — **no Jetpack Compose, no Compose dependencies anywhere.**
- **Background threading (non‑network):** DB work runs on a single‑thread `Executor`; results surface via
  `LiveData.postValue` (thread‑safe). No coroutines, to keep one consistent threading model.

**Existing baseline (already in the repo — do not regenerate):**
- Android Studio "Empty Views Activity" scaffold: `MainActivity` (edge‑to‑edge Hello World), version catalog
  (`gradle/libs.versions.toml`), Material3 DayNight NoActionBar theme.
- `compileSdk/targetSdk = 36`, **`minSdk = 26`**, AGP **8.13.2**, Kotlin **2.0.21**, Gradle **8.13**, Java **11**.
- Dependencies present: core‑ktx 1.18.0, appcompat 1.7.1, material 1.13.0, activity 1.13.0, constraintlayout 2.2.1.
- ProGuard file exists but `isMinifyEnabled = false`.
- `minSdk 26` is convenient: notification channels (API 26) always apply, and `POST_NOTIFICATIONS` (API 33) still
  needs a *runtime* request on newer devices — perfect for the I6 manifest‑vs‑runtime permission contrast.

---

## Outcome coverage matrix (where each graded item is earned)

| Outcome | Minimal | Desired | Earned in phase(s) |
|---|---|---|---|
| **I1** Architecture & resources | Resource mgmt, no hardcoding, manifest analysis | Custom styles/themes; lifecycle vs JFrame/Page | 1, 12 + Defense Notes |
| **I2** Advanced UI | RecyclerView+Adapter+ViewHolder, CardView, ViewPager, Material | Custom views, animation system, animated splash | 4, 8, 9 |
| **I3** Architecture components | Activity lifecycle + rotation state, implicit+explicit Intents+params, menus, dialogs, settings | Static+dynamic Fragments, back stack, NavigationDrawer | 4, 7, 9, 12 |
| **I4** Data layer | DB model, CRUD via SQLiteOpenHelper, SharedPreferences static+dynamic | CRUD abstraction, ContentProvider+ContentResolver, SharedPreferences extension fns | 2, 5, 6, 12 |
| **I5** Services & async | BroadcastReceiver notification, WorkManager Worker | Async server comms, REST download+parse→entities, Handler+Looper | 10, 11 |
| **I6** Security | ConnectivityManager, NotificationManager, AlarmManager, obfuscation, signing keys, PendingIntent (alarm/activity/notification) | Manifest‑only + runtime permissions, explain the difference | 10, 11, 13 + Defense Notes |

Each phase below produces a **runnable/testable increment** — you can build, install, and verify before moving on.

---

## Phase 1 — Project setup, resource foundation, Application & theme

**Goal:** Turn the scaffold into a properly‑resourced, multilingual, themed shell that builds and launches. Establish
the "no hardcoded values" discipline and the `Application` entry point the rest of the app hangs off.

**Create / change:**
- **Gradle** (`gradle/libs.versions.toml` + `app/build.gradle.kts`):
  - Add the [dependencies listed below](#gradle-dependencies-to-add) (lifecycle, fragment‑ktx, recyclerview,
    viewpager2, preference‑ktx, work‑runtime‑ktx, swiperefreshlayout).
  - `android { buildFeatures { viewBinding = true } }`.
  - Keep `isMinifyEnabled = false` for now (flipped on in Phase 13).
- **`CalorieApp : Application`** (`hr.algebra.androidfinal.CalorieApp`): create the notification channel (safe on
  API 26+), apply the saved theme/`AppCompatDelegate.setDefaultNightMode(...)` from prefs (prefs land in Phase 2 —
  stub the read until then). Register via `android:name=".CalorieApp"` in the manifest.
- **Resources (the I1 core):**
  - `res/values/strings.xml` — every user‑facing string (English default). `res/values-hr/strings.xml` — Croatian
    translations. Nothing hardcoded in layouts/code from here on.
  - `res/values/colors.xml` — semantic palette (`brand_primary`, `brand_on_primary`, `calorie_ring_track`,
    `macro_protein`, `macro_carbs`, `macro_fat`, surface/error colors).
  - `res/values/dimens.xml` — spacing scale (`spacing_xs…xl`), card radius/elevation, ring stroke width, text sizes.
  - `res/values/themes.xml` (+ `res/values-night/themes.xml`) — extend `Theme.Material3.DayNight.NoActionBar`,
    set `colorPrimary`/`colorSecondary`/etc. **Custom styles** (I1 desired): `Widget.Calorie.Card`,
    `Widget.Calorie.Button.Primary`, `TextAppearance.Calorie.Headline`, `TextAppearance.Calorie.Stat`.
  - Vector drawables in `res/drawable/` for icons (`ic_dashboard`, `ic_history`, `ic_profile`, `ic_settings`,
    `ic_add`, `ic_delete`, `ic_share`, `ic_notification`) + an `ic_app_logo` for the splash.
  - `res/menu/` placeholder, `res/mipmap` launcher icons already present.
- **`util/Constants.kt`** — keys, request codes, channel IDs, the OFF base URL, default reminder hour (13).

**Outcomes:** I1 minimal (resource management, i18n scaffolding, custom styles → I1 desired), groundwork for all.

**Depends on:** nothing (first phase).

**Gotchas:**
- With `android.nonTransitiveRClass=true` (already set), reference your *own* R as `hr.algebra.androidfinal.R`;
  Material/AndroidX resources live under their own R — don't expect a flat merged R.
- Don't put colors directly in themes; reference `@color/...` so night mode and theming stay centralized.
- Keep `supportsRtl="true"` and use `start/end` (not `left/right`) in layouts so Croatian/RTL mirroring is free.
- Provide a `values-hr` value for **every** string key, or the app silently falls back to English for missing ones.

**Runnable check:** App builds and launches to the (still placeholder) main screen; flipping system language to
Croatian and toggling dark mode visibly re‑themes and re‑localizes.

---

## Phase 2 — SharedPreferences layer (extensions + manager)

**Goal:** A clean, reusable settings/preferences layer used by onboarding, theming, login‑state routing, and the
reminder schedule. Demonstrates SharedPreferences **statically and dynamically**, plus **extension functions**
(I4 desired).

**Create / change:**
- **`data/local/prefs/SharedPreferencesExt.kt`** — inline `reified` extension functions:
  `SharedPreferences.put(key, value)` (typed: Int/Long/Float/Boolean/String) and `get(key, default)`, plus a small
  `edit { }` helper. This is the literal "ekstenzijske metode za SharedPreferences" deliverable.
- **`data/local/prefs/PrefsManager.kt`** — a thin object/class wrapping the app's *private* prefs file
  (`context.getSharedPreferences(APP_PREFS, MODE_PRIVATE)`) with named, typed properties:
  `isOnboarded`, `userId`, `dailyTargetKcal`, `userName`, `reminderHour`, `nightMode`. **This is the "static"
  usage** — fixed keys, app‑controlled.
- The **"dynamic" usage** is wired in Phase 12: `PreferenceManager.getDefaultSharedPreferences()` driven by a
  `PreferenceFragmentCompat` whose keys come from an XML preference screen.

**Outcomes:** I4 minimal (SharedPreferences static) + I4 desired (extension functions). Completes in Phase 12 (dynamic).

**Depends on:** Phase 1 (Constants, CalorieApp).

**Gotchas:**
- Extension functions on `SharedPreferences` returning different types need either overloads or a `reified` generic
  with a `when (T::class)` — keep it type‑safe, don't stringify everything.
- Have `CalorieApp` read `nightMode` from `PrefsManager` now that it exists (close the Phase 1 stub).

**Runnable check:** A temporary debug write/read round‑trips a value across app restarts (verify via Logcat or the
Device Explorer `shared_prefs/` file).

---

## Phase 3 — Domain model + CalorieCalculator (pure Kotlin, unit‑tested)

**Goal:** Lock down the data shapes and the math before any UI. This layer has **zero Android dependencies**, so it's
unit‑testable on the JVM — replace the existing `ExampleUnitTest` with real coverage.

**Create / change:**
- **`domain/model/`**: `User`, `FoodItem`, `FoodLogEntry` as `data class`es; enums `Gender`, `ActivityLevel`
  (carries its TDEE multiplier: 1.2/1.375/1.55/1.725), `Goal` (carries its kcal delta: −500/0/+500).
- **`domain/CalorieCalculator.kt`** (`object`): `bmr(user)` (Mifflin‑St Jeor, gender‑branched), `tdee(bmr, level)`,
  `dailyTarget(user)` = `tdee` + goal delta, rounded to a sensible int. Pure functions.
  - Men: `BMR = 10*weight + 6.25*height − 5*age + 5`
  - Women: `BMR = 10*weight + 6.25*height − 5*age − 161`
- **`app/src/test/.../CalorieCalculatorTest.kt`** — table‑driven cases for both genders, all levels/goals,
  asserting against hand‑computed values from the spec formulas.

**Outcomes:** Underpins I1 (clean layering/SRP — domain isolated) and feeds I2/I3/I4 UI & persistence. Demonstrates
the functional/OO Kotlin richness the brief asks for (enums with behavior, pure functions, data classes).

**Depends on:** nothing in‑app (can be done in parallel with Phase 1/2).

**Gotchas:**
- Mifflin‑St Jeor uses **kg** and **cm** directly — validate/normalize units at the input boundary (Phase 4), not in
  the formula.
- Keep rounding in one place so the dashboard, onboarding result, and DB stored value never disagree by 1 kcal.

**Runnable check:** `./gradlew test` (or run the test class in Android Studio) — all calculator cases green.

---

## Phase 4 — Splash + Onboarding (ViewPager2) + animation system + routing

**Goal:** First real, demoable user flow: an **animated splash** that routes by login state, then a multi‑step
**ViewPager** onboarding form that collects inputs, computes the target via `CalorieCalculator`, persists it, and
hands off to Main. Proves rotation state preservation and the custom animation mechanism.

**Create / change:**
- **`util/animation/`** — the reusable **animation system** (I2 desired): `Animations.kt` (factory for fade/scale/
  slide with shared duration/interpolator constants from `dimens`/`Constants`) and `AnimationExt.kt`
  (`View.fadeIn()`, `View.popIn()`, `View.slideUp()`). XML sets live in `res/anim/` and `res/animator/`.
- **`ui/splash/SplashActivity`** — the **LAUNCHER** activity. A fullscreen no‑action‑bar themed screen that runs the
  logo through the animation system, then routes: `PrefsManager.isOnboarded` → `MainActivity`, else
  `OnboardingActivity`. Uses `Handler(Looper.getMainLooper()).postDelayed { ... }` for the deferred hand‑off (a
  light, honest second use of Handler/Looper).
- **`ui/onboarding/`**:
  - `OnboardingActivity` — hosts a `ViewPager2` + `TabLayout`/dots + Next/Back buttons.
  - `OnboardingPagerAdapter : FragmentStateAdapter` — pages: `StepIdentityFragment` (name/age/gender),
    `StepBodyFragment` (height/weight/activity), `StepGoalFragment` (goal + computed‑target preview).
  - `OnboardingViewModel : ViewModel` — holds the in‑progress `User` builder in `LiveData`; **survives rotation**.
  - On finish: persist `User` to prefs (and to the DB in Phase 5), set `isOnboarded = true`, `startActivity(Main)`,
    `finish()`.
- Move `MainActivity` to a temporary placeholder destination (full version in Phase 7). Update the manifest:
  Splash = LAUNCHER, register `OnboardingActivity`, demote `MainActivity`'s launcher intent‑filter.

**Outcomes:** I2 (ViewPager, Material `TextInputLayout` inputs), I2 desired (animation system + animated splash),
I3 (Activity lifecycle + **rotation state preservation** via ViewModel/`onSaveInstanceState`; explicit Intent
hand‑offs). First taste of I4 (writes prefs).

**Depends on:** Phases 1–3.

**Gotchas:**
- **Do not** add `android:configChanges="orientation|screenSize"` to dodge rotation — the spec *grades* proper state
  preservation. Keep transient form state in the ViewModel; restore scroll/focus via `onSaveInstanceState`.
- `FragmentStateAdapter` recreates pages — never hold page state in the fragment; read/write through the shared
  `OnboardingViewModel` (`by activityViewModels()`).
- On Android 12+ the system shows its own splash first; keep the splash theme minimal so you don't get a
  double‑flash, then run *your* animation in `SplashActivity` (mention both in defense).
- Validate inputs (age/height/weight ranges, required fields) before allowing "Finish".

**Runnable check:** Fresh install → animated splash → onboarding → enter data → see computed target → land on
placeholder Main. Kill/relaunch → splash routes straight to Main. Rotate mid‑form → entered values survive.

---

## Phase 5 — SQLite persistence: contract, helper, CRUD abstraction, repositories

**Goal:** The durable data layer with **SQLiteOpenHelper** and a **CRUD abstraction** (I4 desired). Persist the
onboarding `User` to the DB and expose `FoodItem`/`User` data through repositories.

**Create / change:**
- **`data/local/DbContract.kt`** — `object`s implementing `BaseColumns` for three tables and their columns:
  - `user` (id, name, age, gender, height_cm, weight_kg, activity_level, goal, daily_target_kcal)
  - `food_item` (id, name, kcal_per_serving, protein, carbs, fat, source[manual|off], off_barcode nullable)
  - `food_log` (id, food_item_id FK, name_snapshot, kcal, protein, carbs, fat, logged_at_epoch, log_date `yyyy-MM-dd`)
- **`data/local/CalorieDbHelper : SQLiteOpenHelper`** — `DB_VERSION = 1`, `onCreate` (DDL for all tables + index on
  `food_log.log_date`), `onUpgrade` (drop/recreate for v1; the **migration story** is a defense talking point),
  `onConfigure` (enable `setForeignKeyConstraintsEnabled(true)`).
- **CRUD abstraction (I4 desired):** `data/local/dao/Crud.kt` — generic interface
  `interface Crud<T> { insert(T): Long; update(T): Int; delete(id: Long): Int; getById(id): T?; getAll(): List<T> }`.
  Implement `UserDao`, `FoodItemDao`, `FoodLogDao` against `SQLiteDatabase` with `ContentValues` + `Cursor`
  row‑mappers (keep mapping in one private `cursorTo…` per DAO — SRP).
- **`data/repository/UserRepository`, `FoodItemRepository`** — sit above the DAOs, run writes/reads on a background
  `Executor`, surface results via `LiveData`. (FoodLog gets a *provider‑backed* repository in Phase 6.)
- Update Phase 4's onboarding finish to also `UserRepository.save(user)` and stash `userId` in prefs.

**Outcomes:** I4 minimal (DB model, full CRUD via SQLiteOpenHelper) + I4 desired (CRUD abstraction layer).

**Depends on:** Phases 2–4.

**Gotchas:**
- Always `close()` cursors (use Kotlin `cursor.use { }`); never touch the DB on the main thread.
- Store a **name/kcal snapshot** on `food_log` so deleting/editing a `food_item` doesn't corrupt history.
- Keep `log_date` as a normalized `yyyy-MM-dd` string for cheap "today" queries; derive it from a single
  `DateUtil.today()` so midnight rollover (Phase 11) is consistent.
- Bump `DB_VERSION` whenever DDL changes — and be ready to explain `onUpgrade`/`onDowngrade` at defense.

**Runnable check:** Onboarding now writes a `user` row (verify via Device Explorer DB or an instrumented DAO test);
re‑onboarding updates rather than duplicates.

---

## Phase 6 — ContentProvider + ContentResolver for FoodLog (I4 desired)

**Goal:** Expose **FoodLog** through a `ContentProvider` that internally uses the CRUD abstraction, and have the app
read/write logs via `ContentResolver` — the explicit I4‑desired separation‑of‑concerns demonstration.

**Create / change:**
- **`data/provider/FoodLogProvider : ContentProvider`** — authority `hr.algebra.androidfinal.provider`,
  `UriMatcher` for `foodlog` (dir) and `foodlog/#` (item), `query/insert/update/delete/getType` delegating to
  `FoodLogDao` (the CRUD abstraction). Call `context.contentResolver.notifyChange(uri, null)` on writes so observers
  refresh live. Register in the manifest: `android:exported="false"`, `android:authorities=...`.
- **`data/provider/FoodLogContract.kt`** — `CONTENT_URI`, MIME types, column names (shared by provider + clients).
- **`data/repository/FoodLogRepository`** — the **client**: talks to `context.contentResolver`
  (`query/insert/delete`), maps cursors to `FoodLogEntry`, exposes `todayLog: LiveData<List<FoodLogEntry>>` and
  `todayTotals: LiveData<MacroTotals>`. Uses a `ContentObserver` (or re‑query on notifyChange) for live updates.

**Outcomes:** I4 desired (ContentProvider + ContentResolver, both lifecycles defensible).

**Depends on:** Phase 5 (DAO/DbHelper).

**Gotchas:**
- `ContentProvider.onCreate()` runs **before** `Application.onCreate()` on some paths — don't reach into app‑level
  singletons that aren't ready; construct the `DbHelper` lazily inside the provider.
- Keep `exported="false"` (no other app needs this data) — and be ready to explain *why* that's the secure default
  (ties into I6).
- WorkManager ships its own startup `ContentProvider`; your provider is independent — don't confuse the two when
  explaining provider lifecycle.

**Runnable check:** `adb shell content query --uri content://hr.algebra.androidfinal.provider/foodlog` returns rows;
`content insert`/`content delete` round‑trip. (No app UI yet — this is verified from the shell or an instrumented
test.)

---

## Phase 7 — Main screen shell: Toolbar + DrawerLayout + Fragment navigation + back stack

**Goal:** The architectural spine of the app — a `MaterialToolbar`, a **Navigation Drawer**, and **dynamic Fragment**
swapping via `FragmentManager` with proper **back‑stack** management (I3 desired).

**Create / change:**
- **`ui/main/MainActivity`** — `DrawerLayout` + `MaterialToolbar` + `com.google.android.material.navigation.NavigationView`,
  `ActionBarDrawerToggle` (hamburger). A `FragmentContainerView` (`@+id/nav_host`) holds the current destination.
  Drawer items → `replace()` into the container with `addToBackStack(tag)` for secondary destinations; the home
  destination (Dashboard) is the back‑stack root (pop to it rather than stacking duplicates).
- **`res/menu/drawer_menu.xml`** — Dashboard, History, Profile, Settings.
- Placeholder fragments now (real content in later phases): `DashboardFragment` (Phase 8), `HistoryFragment`,
  `ProfileFragment`, `SettingsFragment` (Phase 12). Each is a dynamic destination.
- **Back‑stack policy:** intercept `onBackPressed`/`OnBackPressedDispatcher` — if drawer open, close it; else normal
  pop; from Dashboard, default exit. Sync the toolbar title + checked drawer item to the visible fragment.
- Persist/restore the selected destination across rotation (`onSaveInstanceState`).

**Outcomes:** I3 desired (NavigationDrawer, dynamic Fragment management, back‑stack control), I2 (Material components),
I3 minimal (Activity lifecycle continuity).

**Depends on:** Phase 4 (routes here), uses View Binding from Phase 1.

**Gotchas:**
- Use the AndroidX `Fragment` + `FragmentContainerView` (not the deprecated framework fragments / `<fragment>` for
  dynamic content). Reserve the XML `<fragment>`/static `android:name` for the *static* fragment in Phase 8.
- After config change, don't blindly `replace()` again in `onCreate` (you'll double‑add) — only add the default
  fragment when `savedInstanceState == null`.
- `ActionBarDrawerToggle` needs `syncState()` in `onPostCreate` and `onConfigurationChanged` forwarding.

**Runnable check:** Drawer opens/closes, switching destinations swaps fragments, hardware Back unwinds the stack
sensibly, rotation keeps the current destination + title.

---

## Phase 8 — Dashboard: custom CalorieRingView, macro cards (static fragment), food‑log RecyclerView

**Goal:** The home screen and the I2 showcase: a **custom animated circular progress** view, **CardView** macro
summaries (delivered via a **static fragment**), and a **RecyclerView + Adapter + ViewHolder** food‑log list bound
to live FoodLog data from the ContentResolver.

**Create / change:**
- **`ui/common/CalorieRingView : View`** (custom component, I2 desired) — `onDraw` with `Paint`/`Canvas` arcs
  (track + progress + center "1200 / 2100 kcal" text), animated sweep via `ValueAnimator` reusing the animation
  system's easing/duration. Custom XML attrs in `res/values/attrs.xml` (`ringColor`, `trackColor`, `strokeWidth`).
- **`ui/dashboard/DashboardFragment`** — greeting ("Hello, {name}" from prefs), hosts the ring, the static macro
  fragment, the FAB, and the log list. Observes `DashboardViewModel`.
- **`ui/dashboard/MacroSummaryFragment`** — the three protein/carbs/fat **MaterialCardView**s; **declared statically**
  in `fragment_dashboard.xml` via `<androidx.fragment.app.FragmentContainerView android:name="...MacroSummaryFragment"/>`.
  This is the **static fragment** half of I3 (the drawer destinations are the dynamic half). It reads the shared
  `DashboardViewModel` via `by activityViewModels()` so the cards and ring update together.
- **`ui/dashboard/FoodLogAdapter : ListAdapter<FoodLogEntry, …>`** with `DiffUtil` and a `FoodLogViewHolder`
  (explicit **ViewHolder pattern** — a defense point). Row layout `item_food_log.xml` = `MaterialCardView` with
  name, kcal, logged time, and a delete affordance.
- **`ui/dashboard/DashboardViewModel`** — exposes `target` (prefs), `consumed`/`macroTotals` and `todayLog` from
  `FoodLogRepository` (ContentResolver‑backed → updates in real time as foods are logged).
- A `FloatingActionButton` → launches `AddFoodActivity` (wired in Phase 9).
- Layout variants: `res/layout-land/fragment_dashboard.xml` and/or `res/layout-sw600dp/...` for tablets/landscape.

**Outcomes:** I2 minimal (RecyclerView+Adapter+ViewHolder, CardView), I2 desired (custom view + animation), I3
(static fragment), I4 (live reads via ContentResolver).

**Depends on:** Phases 6 (FoodLogRepository), 7 (host), 4 (animation system).

**Gotchas:**
- Custom `View`: handle `onMeasure` for `wrap_content`, support padding, and **don't allocate `Paint` in `onDraw`**
  (allocate once in init).
- `ListAdapter` + `DiffUtil` needs stable equality — `FoodLogEntry` as a `data class` with a real `id`.
- Provide `res/layout-land` / `sw600dp` variants and use `dimens` so the ring and cards reflow on rotation and
  larger screens (I1 multi‑device requirement).

**Runnable check:** Dashboard shows greeting, ring at correct %, macro cards, and today's log; the ring animates on
entry; rotating and resizing reflow cleanly. (Log is empty until Phase 9 adds entries.)

---

## Phase 9 — Food logging: AddFoodActivity (explicit Intent + result), manual entry, delete dialog, menus

**Goal:** Close the core loop — add and remove foods. Demonstrates **explicit Intents with parameter passing and a
returned result**, the **ViewPager tabs**, **dialogs**, and **menus**.

**Create / change:**
- **`ui/addfood/AddFoodActivity`** — launched from the Dashboard FAB via **explicit Intent**, passing the target
  `log_date` as an extra; returns the created `FoodLogEntry` id via the **Activity Result API**
  (`registerForActivityResult`). Hosts a `TabLayout` + `ViewPager2` with two tabs:
  - **`ManualEntryFragment`** — `TextInputLayout` fields (name, kcal, optional macros) → writes via
    `FoodLogRepository.add(...)` (ContentResolver → provider → DAO → DB).
  - **`ApiSearchFragment`** — Open Food Facts search (built in Phase 10); stub the network call now, wire it next.
- **Delete** — long‑press / overflow on a log row opens an `AlertDialog` (confirm) → `FoodLogRepository.delete(id)`.
  Provide a `ContextMenu` (or `PopupMenu`) on rows for delete/edit.
- **Options menu** (`res/menu/main_menu.xml` on the Dashboard toolbar): **Share progress** (implicit Intent,
  `ACTION_SEND` text summary), **Settings** (opens Settings destination), **About** (`DialogFragment`).
- **Implicit Intent #2:** "View on Open Food Facts" on an API result row → `ACTION_VIEW` the product URL in a browser.

**Outcomes:** I3 minimal (explicit + **implicit** Intents, parameter passing, **menus**, **dialogs**), I2 (ViewPager
tabs, CardView results), I4 (CRUD writes/deletes through the provider).

**Depends on:** Phases 6, 7, 8.

**Gotchas:**
- Prefer the **Activity Result API** over deprecated `startActivityForResult`/`onActivityResult`.
- Guard the implicit `ACTION_VIEW`/`ACTION_SEND` with `resolveActivity`/`try‑catch ActivityNotFoundException` so a
  device with no browser/email client doesn't crash.
- Validate manual input (non‑empty name, kcal ≥ 0) before insert.
- After a successful add, the Dashboard must reflect it **without** manual refresh — that's the `notifyChange` +
  observer wiring from Phase 6 paying off; verify it.

**Runnable check:** FAB → manual add → return to dashboard → ring/cards/list update live. Long‑press → confirm →
delete updates live. Share opens the chooser; About dialog shows.

---

## Phase 10 — Open Food Facts API: HttpURLConnection + HandlerThread/Handler/Looper, JSON→entities, connectivity

**Goal:** The I5‑desired async server communication: search real foods over the network on a background `Looper`,
parse JSON into entities, and display them — gated by a **ConnectivityManager** check (I6).

**Create / change:**
- **`util/NetworkUtil.kt`** — `isOnline(context)` via `ConnectivityManager`/`NetworkCapabilities` (I6 system service).
- **`data/remote/OpenFoodFactsClient`** — the **Handler/Looper** core:
  - A `HandlerThread` ("off-net") provides a background `Looper`; a `Handler` on it runs the blocking
    `HttpURLConnection` GET to
    `https://world.openfoodfacts.org/cgi/search.pl?search_terms={q}&search_simple=1&action=process&json=1&page_size=20`.
    Read the stream, hand the body to the parser.
  - A `Handler(Looper.getMainLooper())` posts the parsed `List<FoodItem>` (or error) back to the caller — this is the
    explicit **inter‑thread communication + deferred execution** the spec wants.
- **`data/remote/FoodJsonParser.kt`** — `org.json` (`JSONObject`/`JSONArray`): map each product → `FoodItem`
  (`product_name`, `nutriments.energy-kcal_100g`, `proteins_100g`, `carbohydrates_100g`, `fat_100g`, barcode).
  Skip products missing a name or energy.
- **`data/repository/FoodSearchRepository`** — calls the client off the main thread, exposes
  `results: LiveData<UiState<List<FoodItem>>>` (Loading/Success/Empty/Error).
- **`ui/addfood/ApiSearchFragment` + `FoodSearchAdapter`** — search box (debounced), results `RecyclerView` of
  `MaterialCardView`s; tapping a result pre‑fills/creates a `FoodLogEntry` (per‑100g → scale by serving grams).
  If `!NetworkUtil.isOnline()`, show an offline state instead of calling the network.

**Outcomes:** I5 desired (async server comms, REST download + JSON parse → entities, **Handler + Looper**),
I6 minimal (ConnectivityManager), reinforces I2 (RecyclerView).

**Depends on:** Phases 8–9 (host + repository pattern + adapter conventions).

**Gotchas:**
- Set `connectTimeout`/`readTimeout`, always `disconnect()` in `finally`, read the error stream on non‑200.
- Open Food Facts nutriments are **per 100 g** — scale to the user's serving grams; many products omit fields, so
  null‑guard every nutriment.
- Never touch Views off the main thread — only the `mainLooper` Handler updates UI; the `HandlerThread` must be
  `quit()`‑ed when done (e.g., `onCleared`/`onDestroy`) to avoid leaks.
- Debounce search input (post‑delayed on the main Handler) so you don't fire a request per keystroke.
- `INTERNET` + `ACCESS_NETWORK_STATE` permissions must be declared (manifest, Phase 13 list) before this works.

**Runnable check:** Search "banana" → spinner → real results list; tap → logged on the dashboard. Turn off
Wi‑Fi/data → offline state, no crash. Confirm UI updates arrive on the main thread (no `CalledFromWrongThreadException`).

---

## Phase 11 — Background & notifications: WorkManager, AlarmManager + PendingIntent + BroadcastReceiver, runtime permission

**Goal:** The services/security backbone: a **Worker** for the midnight rollover, and an **AlarmManager →
PendingIntent → BroadcastReceiver → NotificationManager** reminder, with the **runtime POST_NOTIFICATIONS**
permission (I6 desired contrast vs manifest‑only perms).

**Create / change:**
- **`service/notify/NotificationHelper.kt`** — builds/sends notifications via `NotificationManagerCompat`; channel
  already created in `CalorieApp`. The tap action uses a **PendingIntent** to open `MainActivity` (PendingIntent #2:
  *activity*).
- **`service/notify/AlarmScheduler.kt`** — schedules a daily ~13:00 reminder with `AlarmManager` and a
  **PendingIntent** (#1: *alarm*) targeting `ReminderReceiver`. Use inexact `setAndAllowWhileIdle`/`setInexact‑
  Repeating` to avoid exact‑alarm permission friction (note exact‑alarm trade‑off in defense).
- **`service/receiver/ReminderReceiver : BroadcastReceiver`** — on fire, checks "did the user log any food today?"
  (FoodLogRepository); if not, posts the reminder notification (PendingIntent #3: *notification* content intent).
  This is the I5 "BroadcastReceiver for in‑app notifications" deliverable.
- **`service/receiver/BootReceiver : BroadcastReceiver`** — `RECEIVE_BOOT_COMPLETED` (manifest‑declared, exported)
  re‑arms the alarm after reboot. Second receiver, shows a *system* broadcast.
- **`service/work/DailyResetWorker : Worker`** — scheduled via `WorkManager` `PeriodicWorkRequest` (~daily): rolls
  the day over (logs are date‑keyed, so "reset" = housekeeping: persist yesterday's summary/streak, re‑arm the
  reminder for the new day, notify observers if the app is open).
- **Runtime permission (I6 desired):** `util/RuntimePermission` helper + request `POST_NOTIFICATIONS` on Android 13+
  via `registerForActivityResult(RequestPermission())` at first dashboard view; degrade gracefully if denied.
- Register receivers + (optional) `SCHEDULE_EXACT_ALARM` in manifest; WorkManager auto‑initializes.

**Outcomes:** I5 minimal (BroadcastReceiver + Worker), I6 minimal (NotificationManager, AlarmManager, PendingIntent
for **alarm + activity + notification**), I6 desired (**runtime** POST_NOTIFICATIONS vs manifest‑only perms).

**Depends on:** Phases 6 (log queries), 9–10 (logging flow), 1 (channel in CalorieApp).

**Gotchas:**
- `PendingIntent` **must** use `FLAG_IMMUTABLE` (required on API 31+) and a stable request code.
- `POST_NOTIFICATIONS` is requested at runtime only on API 33+; on 26–32 it's implicitly granted — branch on
  `Build.VERSION`. The manifest `<uses-permission>` is still required on 33+.
- `setInexactRepeating` won't fire at exactly 13:00 (Doze) — fine for a reminder; say so rather than fighting Doze
  with exact alarms.
- WorkManager `PeriodicWorkRequest` minimum interval is 15 min and won't hit midnight precisely — if you need a sharp
  rollover, pair it with an AlarmManager tick; for grading, the periodic Worker + date‑keyed queries suffice.
- Re‑arm the alarm from `BootReceiver` and `DailyResetWorker`, or it dies after reboot/first fire.

**Runnable check:** Force the reminder (temporarily schedule +1 min) with no food logged → notification appears →
tap opens the app. Deny POST_NOTIFICATIONS on a 33+ emulator → no crash, graceful message. Reboot emulator → alarm
re‑arms (Logcat).

---

## Phase 12 — Settings, dynamic SharedPreferences, i18n & multi‑device polish

**Goal:** A real **Settings** screen (I3 minimal "settings") that drives **dynamic SharedPreferences** (I4),
finishes localization, and verifies multi‑orientation/size support.

**Create / change:**
- **`ui/settings/SettingsFragment : PreferenceFragmentCompat`** + `res/xml/preferences.xml` — theme (light/dark/
  system → `AppCompatDelegate`), reminder time, units (kg/cm only for now), language hint, "clear data". Backed by
  `PreferenceManager.getDefaultSharedPreferences()` — the **dynamic** SharedPreferences usage (keys defined in XML,
  values managed by the preference framework), complementing the **static** `PrefsManager` from Phase 2.
- React to preference changes: re‑apply night mode immediately; reschedule the alarm when reminder time changes
  (`OnSharedPreferenceChangeListener`).
- **`ui/profile/ProfileFragment`** — view/edit the `User`; recompute and persist the target on save (reuses
  `CalorieCalculator` + `UserRepository`).
- **`ui/history/HistoryFragment`** — past days from `food_log` grouped by `log_date` (RecyclerView), proving the
  date‑keyed schema and another query path.
- Finalize `values-hr/strings.xml`; add `res/layout-land` / `res/values-sw600dp/dimens.xml` where reflow is rough;
  audit every layout for hardcoded text/sizes/colors.

**Outcomes:** I3 minimal (settings, dialogs), I4 minimal (SharedPreferences dynamic), I1 (i18n + multi‑device
completeness).

**Depends on:** Phases 2, 5, 7, 11.

**Gotchas:**
- `PreferenceFragmentCompat` needs `androidx.preference:preference-ktx` and a `Theme` that defines
  `preferenceTheme` — set it in your app theme or preferences won't inflate.
- Changing locale at runtime is fragile; for grading, system‑language switching (values‑hr) is enough — don't
  hand‑roll a per‑app locale unless you also handle `AppCompatDelegate.setApplicationLocales` (mention as an option).
- Keep static (`PrefsManager`) and dynamic (default prefs) responsibilities distinct so you can articulate *why* both
  exist at defense.

**Runnable check:** Settings changes theme/reminder live and persist; Croatian shows end‑to‑end; landscape/tablet
layouts hold up across all screens.

---

## Phase 13 — Security hardening & release build: R8/ProGuard, signing, manifest audit

**Goal:** The remaining I6 minimal items — **code obfuscation** and **app signing keys** — plus a final manifest and
permission audit, producing a signed, minified release APK.

**Create / change:**
- **`app/build.gradle.kts`**: `release { isMinifyEnabled = true; isShrinkResources = true }` keeping the existing
  `proguard-android-optimize.txt` + `proguard-rules.pro`.
- **`app/proguard-rules.pro`** keep rules: the `ContentProvider`, `BroadcastReceiver`s, the `Application`, the
  `Worker`, any class instantiated reflectively, and `-keep` on model classes if you serialize them. (Manual JSON
  parsing means few reflection issues — verify the minified build still searches/parses OFF results.)
- **App signing:** generate a release keystore (`keytool`), add a `signingConfigs { release { ... } }` reading
  credentials from `local.properties`/env (never commit the keystore or passwords; `.gitignore` already excludes
  `local.properties`). Document the keystore generation + `versionCode`/`versionName` for the defense.
- **Manifest audit:** confirm all `<uses-permission>`, `android:exported` on every component (explicit on
  31+ targets), provider authority, receiver intent‑filters, `android:name=".CalorieApp"`, theme, `supportsRtl`.

**Outcomes:** I6 minimal (obfuscation, signing keys), final I1 manifest analysis material.

**Depends on:** all prior phases (you minify the finished app).

**Gotchas:**
- Test the **release** build, not just debug — minification/resource‑shrinking can strip something the app needs at
  runtime (especially reflection‑touched classes). Search the OFF API and log a food on the release build.
- Every component must set `android:exported` explicitly (build fails on 31+ otherwise) — exported `false` for the
  provider and internal receivers, `true` only for the launcher and `BootReceiver`.
- Keep the keystore + passwords out of version control; show the `signingConfig` wiring, not the secrets.

**Runnable check:** `./gradlew assembleRelease` produces a **signed, minified** APK that installs and runs the full
flow end‑to‑end.

---

## Suggested package structure

```
hr.algebra.androidfinal
├─ CalorieApp.kt                      // Application: notif channel, theme, WorkManager kickoff
├─ data
│  ├─ local
│  │  ├─ DbContract.kt                // BaseColumns table/column contracts
│  │  ├─ CalorieDbHelper.kt           // SQLiteOpenHelper (onCreate/onUpgrade/onConfigure)
│  │  ├─ dao
│  │  │  ├─ Crud.kt                   // generic CRUD abstraction (I4 desired)
│  │  │  ├─ UserDao.kt
│  │  │  ├─ FoodItemDao.kt
│  │  │  └─ FoodLogDao.kt
│  │  └─ prefs
│  │     ├─ PrefsManager.kt           // static SharedPreferences
│  │     └─ SharedPreferencesExt.kt   // extension functions (I4 desired)
│  ├─ provider
│  │  ├─ FoodLogProvider.kt           // ContentProvider over the CRUD abstraction
│  │  └─ FoodLogContract.kt           // CONTENT_URI, MIME types
│  ├─ remote
│  │  ├─ OpenFoodFactsClient.kt       // HttpURLConnection + HandlerThread/Handler/Looper
│  │  └─ FoodJsonParser.kt            // org.json → FoodItem
│  └─ repository
│     ├─ UserRepository.kt
│     ├─ FoodItemRepository.kt
│     ├─ FoodLogRepository.kt         // client via ContentResolver
│     └─ FoodSearchRepository.kt
├─ domain
│  ├─ model { User, FoodItem, FoodLogEntry, Gender, ActivityLevel, Goal, MacroTotals }
│  └─ CalorieCalculator.kt            // pure Mifflin‑St Jeor / TDEE / goal (unit‑tested)
├─ ui
│  ├─ splash      { SplashActivity }
│  ├─ onboarding  { OnboardingActivity, OnboardingViewModel, OnboardingPagerAdapter, Step*Fragment }
│  ├─ main        { MainActivity }                          // DrawerLayout host
│  ├─ dashboard   { DashboardFragment, DashboardViewModel, MacroSummaryFragment(static), FoodLogAdapter }
│  ├─ addfood     { AddFoodActivity, AddFoodViewModel, ManualEntryFragment, ApiSearchFragment, FoodSearchAdapter }
│  ├─ history     { HistoryFragment, HistoryAdapter }
│  ├─ profile     { ProfileFragment }
│  ├─ settings    { SettingsFragment }                      // PreferenceFragmentCompat
│  └─ common      { CalorieRingView, UiState, base helpers }
├─ service
│  ├─ work        { DailyResetWorker }
│  ├─ receiver    { ReminderReceiver, BootReceiver }
│  └─ notify      { NotificationHelper, AlarmScheduler }
└─ util
   ├─ animation   { Animations.kt, AnimationExt.kt }
   ├─ NetworkUtil.kt                  // ConnectivityManager
   ├─ RuntimePermission.kt            // POST_NOTIFICATIONS
   ├─ DateUtil.kt                     // today() / log_date formatting
   ├─ Constants.kt
   └─ ext { ViewExt.kt, ContextExt.kt }
```

---

## Gradle dependencies to add

Already present (keep): `core-ktx 1.18.0`, `appcompat 1.7.1`, `material 1.13.0` (pulls RecyclerView, CardView,
DrawerLayout, CoordinatorLayout, FAB, TabLayout, NavigationView transitively), `activity 1.13.0`,
`constraintlayout 2.2.1`, `junit 4.13.2`, test runners.

Add to `gradle/libs.versions.toml` + `app/build.gradle.kts` (verify latest stable in Android Studio; suggested):

| Library | Coordinate | ~Version |
|---|---|---|
| Lifecycle ViewModel | `androidx.lifecycle:lifecycle-viewmodel-ktx` | 2.9.x |
| Lifecycle LiveData | `androidx.lifecycle:lifecycle-livedata-ktx` | 2.9.x |
| Lifecycle runtime | `androidx.lifecycle:lifecycle-runtime-ktx` | 2.9.x |
| Fragment KTX | `androidx.fragment:fragment-ktx` | 1.8.x |
| RecyclerView (explicit) | `androidx.recyclerview:recyclerview` | 1.4.x |
| ViewPager2 | `androidx.viewpager2:viewpager2` | 1.1.x |
| Preference KTX | `androidx.preference:preference-ktx` | 1.2.1 |
| WorkManager | `androidx.work:work-runtime-ktx` | 2.10.x |
| SwipeRefresh (optional) | `androidx.swiperefreshlayout:swiperefreshlayout` | 1.1.0 |

Plus `buildFeatures { viewBinding = true }`. **No** Retrofit/OkHttp/Gson/Moshi (manual `HttpURLConnection` +
`org.json`), **no** coroutines, **no** Room, **no** Navigation Component, **no Compose** — all by design to match the
chosen mechanisms.

---

## Permissions (AndroidManifest.xml)

**Manifest‑only (normal — granted at install, the I6 "manifest‑only" set):**
- `android.permission.INTERNET` — Open Food Facts calls.
- `android.permission.ACCESS_NETWORK_STATE` — ConnectivityManager pre‑check.
- `android.permission.RECEIVE_BOOT_COMPLETED` — re‑arm the reminder alarm after reboot (BootReceiver).
- `android.permission.VIBRATE` — notification vibration (optional).
- `android.permission.SCHEDULE_EXACT_ALARM` — *only if* you opt into exact alarms (otherwise omit and use inexact).

**Runtime (dangerous — request at execution, the I6 "RuntimePermission" demonstration):**
- `android.permission.POST_NOTIFICATIONS` — declared in the manifest **and** requested at runtime on Android 13+
  (API 33). On API 26–32 it's implicitly granted; this version split is exactly the manifest‑vs‑runtime contrast to
  argue at defense.

Manifest also declares: `android:name=".CalorieApp"`; activities Splash (LAUNCHER), Onboarding, Main, AddFood;
`provider` `FoodLogProvider` (`exported="false"`, `authorities="hr.algebra.androidfinal.provider"`); receivers
`ReminderReceiver` (`exported="false"`) and `BootReceiver` (`exported="true"` + boot intent‑filter); `supportsRtl`,
theme, backup rules. Every component sets `android:exported` explicitly.

---

## Defense Notes (the "explain at defense" desired outcomes — prep, not code)

- **I1 — manifest analysis & lifecycle vs web/desktop:** Walk the manifest (application node, components, perms,
  provider authority, exported flags). Compare the Android **Activity/Fragment lifecycle** (`onCreate→…→onDestroy`,
  recreation on rotation, process death) against Swing **JFrame**/Web **Page/Form** (no OS‑driven destroy/recreate,
  no config‑change rebuild, single long‑lived window) — and how ViewModel/`onSaveInstanceState` solve what desktop/web
  never face.
- **I2 — ViewHolder pattern:** recycling, `findViewById` amortization, `DiffUtil` vs `notifyDataSetChanged`.
- **I3 — NavigationDrawer + back stack:** DrawerLayout/NavigationView anatomy, static vs dynamic fragments,
  `addToBackStack`/`popBackStack`, why the home destination is the stack root.
- **I4 — SQLiteOpenHelper migration lifecycle** (`onCreate`/`onUpgrade`/`onDowngrade`, `DB_VERSION` bumps) and
  **ContentProvider lifecycle** (`onCreate` ordering vs Application, CRUD over `UriMatcher`, `notifyChange`,
  separation of concerns vs a direct DAO call).
- **I5 — BroadcastReceiver vs Service vs Worker:** lifetimes, when each is appropriate; how Handler/Looper give
  inter‑thread messaging + deferred execution.
- **I6 — security:** obfuscation/shrinking (R8) purpose, app signing keys (keystore, why), PendingIntent (mutability
  flags, delegating capability to a non‑owner), and **manifest‑only vs runtime permissions** (normal vs dangerous,
  the 33+ POST_NOTIFICATIONS flow, revocability).

---

## End‑to‑end verification (final acceptance)

1. Fresh install → animated splash → onboarding (rotate mid‑form, values survive) → target computed → dashboard.
2. Log a food manually and via Open Food Facts search (toggle Wi‑Fi off → graceful offline) → ring/cards/list update
   live; delete via confirm dialog updates live.
3. Settings: switch theme + reminder time (persist & apply); switch system language to Croatian (full localization).
4. Force the reminder with no food logged → notification → tap opens app; deny POST_NOTIFICATIONS on 33+ → no crash.
5. Rotate every screen and run on a tablet/`sw600dp` layout → state preserved, layouts reflow.
6. `./gradlew test` green; `./gradlew assembleRelease` → signed, minified APK runs the full flow.
7. `adb shell content query --uri content://hr.algebra.androidfinal.provider/foodlog` returns the logged rows.