# Opuix Gallery — Android R8 release shrinking rules
-keep class com.nl8526.opuix.gallery.MainActivity { *; }
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Strip verbose/debug Android log calls in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Silence benign warnings from Compose / Kotlin reflection-free paths
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
