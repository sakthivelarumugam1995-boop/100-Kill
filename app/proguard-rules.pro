# Project-specific R8 / ProGuard rules for 100 Kill.
# Base optimizations come from proguard-android-optimize.txt and library consumer rules.

# Preserve line numbers for readable Play Console crash reports (deobfuscated with mapping.txt).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve enum names persisted to Android DataStore (GraphicsQuality & RenderMode lookups).
-keepclassmembers enum com.example.game.GraphicsQuality {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepnames enum com.example.game.GraphicsQuality { *; }

-keepclassmembers enum com.example.game.RenderMode {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepnames enum com.example.game.RenderMode { *; }
