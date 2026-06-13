# =============================================================================
# Calorie Tracker — project-specific R8 / ProGuard keep rules
# =============================================================================
# R8 (the AGP default shrinker) applies proguard-android-optimize.txt first,
# then these rules.  Only classes that are instantiated reflectively or
# referenced by name outside the compiled code need explicit keep rules.
# Everything else is safe to shrink and rename.
#
# Defense talking points (I6 minimal — obfuscation):
#   - R8 removes dead code, renames classes/methods/fields with short names.
#   - isShrinkResources removes unreferenced drawables, layouts, strings.
#   - Keep rules protect entry points the compiler cannot see statically
#     (manifest references, WorkManager class-name lookup, SQLite column names).
# =============================================================================


# ── Android manifest entry points ────────────────────────────────────────────
# The OS instantiates these by class name from AndroidManifest.xml.
# R8 cannot detect this usage statically, so every manifest-referenced class
# must be kept with its constructor.

-keep class hr.algebra.androidfinal.CalorieApp { *; }

-keep class hr.algebra.androidfinal.ui.splash.SplashActivity { *; }
-keep class hr.algebra.androidfinal.ui.onboarding.OnboardingActivity { *; }
-keep class hr.algebra.androidfinal.MainActivity { *; }
-keep class hr.algebra.androidfinal.ui.addfood.AddFoodActivity { *; }

-keep class hr.algebra.androidfinal.data.provider.FoodLogProvider { *; }

-keep class hr.algebra.androidfinal.service.receiver.ReminderReceiver { *; }
-keep class hr.algebra.androidfinal.service.receiver.BootReceiver { *; }


# ── WorkManager worker ────────────────────────────────────────────────────────
# WorkManager resolves the Worker class by its fully-qualified name stored in
# the WorkRequest. If R8 renames DailyResetWorker the job silently never runs.

-keep class hr.algebra.androidfinal.service.work.DailyResetWorker { *; }


# ── Domain model enums ────────────────────────────────────────────────────────
# Gender, ActivityLevel, and Goal are stored in SQLite as enum.name() strings
# and later restored via Enum.valueOf(). R8 must not rename the enum constants
# or the DB row-to-model mapping will throw IllegalArgumentException at runtime.

-keepnames enum hr.algebra.androidfinal.domain.model.Gender
-keepnames enum hr.algebra.androidfinal.domain.model.ActivityLevel
-keepnames enum hr.algebra.androidfinal.domain.model.Goal
-keepnames enum hr.algebra.androidfinal.domain.model.FoodSource


# ── Domain data classes ───────────────────────────────────────────────────────
# User, FoodItem, FoodLogEntry, and MacroTotals are mapped from SQLite Cursors
# and ContentValues using field names.  Keeping their names costs little and
# avoids hard-to-diagnose runtime mapping errors if the schema touches
# reflection in a future refactor.

-keep class hr.algebra.androidfinal.domain.model.User { *; }
-keep class hr.algebra.androidfinal.domain.model.FoodItem { *; }
-keep class hr.algebra.androidfinal.domain.model.FoodLogEntry { *; }
-keep class hr.algebra.androidfinal.domain.model.MacroTotals { *; }


# ── Useful debug info in stack traces ─────────────────────────────────────────
# Keeps source-file names and line numbers so a release crash report is
# readable.  Does NOT undo obfuscation — class/method names are still renamed.

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile


# ── Suppress warnings for optional dependencies ───────────────────────────────
# org.json is part of the Android runtime; R8 warns about "missing classes"
# when it sees the import but the jar is provided by the platform, not the app.

-dontwarn org.json.**