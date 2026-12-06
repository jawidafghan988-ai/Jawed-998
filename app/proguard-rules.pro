# R8 / ProGuard rules for AA — THE ROTATION (BAMIK Signature Edition)

# Strip verbose/debug/info logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int d(...);
}

# Preserve DataStore Preferences protobuf lite runtime fields
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Preserve Kotlin metadata & coroutine intrinsics if needed
-keepattributes Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile
