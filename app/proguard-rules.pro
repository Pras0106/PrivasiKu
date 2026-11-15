# PrivasiKu Security & Optimization Proguard Rules

# Preserve Room Database Entities and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# SQLCipher
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }

# OkHttp & Zero-Knowledge API
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Signature
-keepattributes *Annotation*
-keep class okhttp3.** { *; }

# Koin Dependency Injection
-keep class io.insert.koin.** { *; }

# Google Tink / ErrorProne annotations (used by androidx.security:security-crypto)
-dontwarn com.google.errorprone.annotations.**

# Strip logging in release builds for privacy
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
