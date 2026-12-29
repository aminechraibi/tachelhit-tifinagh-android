# Project-specific ProGuard / R8 rules for Tachelhit

# Keep stack trace line numbers readable for Diagnostics & crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database & generated implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# DataStore Preferences
-dontwarn androidx.datastore.**

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**

# Domain enums serialized by name in Room & JSON backups
-keep enum com.example.domain.model.** { *; }
-keep enum com.example.data.diagnostics.LogLevel { *; }

# Keep Android backup & diagnostic models intact
-keep class com.example.data.local.**Entity { *; }
