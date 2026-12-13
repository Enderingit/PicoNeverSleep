# Keep LSPosed entry points.
-keep class com.hamer.piconeversleep.** { *; }

# Keep Xposed API classes (provided by framework)
-keep class de.robv.android.xposed.** { *; }
-dontwarn de.robv.android.xposed.**
