# Morphic ProGuard / R8 Rules
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes SourceFile,LineNumberTable

# Kotlinx Serialization (Backup Models & Type-Safe Navigation Routes)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.morphic.habittracker.**$$serializer { *; }
-keepclassmembers class com.morphic.habittracker.** { *** Companion; }
-keep @kotlinx.serialization.Serializable class com.morphic.habittracker.data.backup.** { *; }
-keep @kotlinx.serialization.Serializable class com.morphic.habittracker.ui.navigation.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Room Database
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.morphic.habittracker.data.db.AppDatabase_Impl { *; }
-dontwarn androidx.room.paging.**

# Hilt & Dagger & WorkManager
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @androidx.hilt.work.HiltWorker class * { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.work.CoroutineWorker {
    <init>(...);
}

# BroadcastReceivers & Foreground Service
-keep class com.morphic.habittracker.notifications.** { *; }
-keep class com.morphic.habittracker.timer.StudyTimerService { *; }
