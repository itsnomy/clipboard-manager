# Advanced Clipboard Manager — R8 rules
# Kotlin + Compose ship consumer rules; nothing reflection-heavy in this app
# (JSON uses org.json, storage uses SQLite), so only safety keeps are needed.

# Keep enum values() / valueOf() used across the app
-keepclassmembers enum com.pocketdev.clipboard_manager.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Remove debug logging calls if any sneak in
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# FileProvider / BackupFileProvider referenced only from the manifest
-keep class com.pocketdev.clipboard_manager.**FileProvider { *; }
