# Opuix Gallery — Android R8 release shrinking rules
-keep class com.nl8526.opuix.gallery.MainActivity { public <init>(); }
-repackageclasses ''
-allowaccessmodification

# Strip Kotlin Intrinsics null checks and verbose/debug Android log calls in release builds
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkNotNull(...);
    public static void checkNotNullParameter(...);
    public static void checkNotNullExpressionValue(...);
    public static void checkReturnedValueIsNotNull(...);
    public static void checkFieldIsNotNull(...);
    public static void checkParameterIsNotNull(...);
    public static void checkExpressionValueIsNotNull(...);
}

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

# Strip Compose Layout Inspector / Perfetto tracing overhead in release builds
-assumenosideeffects class androidx.compose.runtime.ComposerKt {
    public static boolean isTraceInProgress() return false;
    public static void traceEventStart(...);
    public static void traceEventEnd();
    public static void sourceInformation(...);
    public static void sourceInformationMarkerStart(...);
    public static void sourceInformationMarkerEnd(...);
}

# Strip coroutine debug assertions in release builds
-assumenosideeffects class kotlinx.coroutines.DebugKt {
    public static boolean getASSERTIONS_ENABLED() return false;
    public static boolean getDEBUG() return false;
    public static boolean getRECOVER_STACK_TRACES() return false;
}

# Silence benign warnings from Compose / Kotlin reflection-free paths
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
