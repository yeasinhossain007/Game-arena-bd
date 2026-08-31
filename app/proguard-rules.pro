# ProGuard / R8 Rules for GameArena BD
# Optimize APK size and protect code while retaining needed reflection/serialized models

# General rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-dontwarn **

# Keep Kotlin Coroutines and Flow
-keep class kotlinx.coroutines.** { *; }

# Keep Room entities, DAOs and database
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Keep Moshi models and adapters
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }

# Keep Retrofit and OkHttp
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }

# Keep Firebase & Credential Manager
-keep class com.google.firebase.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Compose UI
-keep class androidx.compose.** { *; }

# Keep app data models & repositories
-keep class com.example.data.** { *; }
-keep class com.example.ui.** { *; }

