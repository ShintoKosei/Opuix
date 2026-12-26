# Opuix Gallery — Desktop JVM ProGuard shrinking rules
# Avoid SkiaParagraph VerifyError on JVM (method specialization rewrites interface return types)
-optimizations !method/specialization/*
-repackageclasses ''
-allowaccessmodification

-keep class com.nl8526.opuix.gallery.MainKt { public static void main(java.lang.String[]); }

# Keep Skiko / Skia JNI bindings safe
-keep class org.jetbrains.skia.** { *; }
-keep class org.jetbrains.skiko.** { *; }

-dontwarn org.jetbrains.skia.**
-dontwarn org.jetbrains.skiko.**
-dontwarn kotlinx.coroutines.**
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
-dontnote org.jetbrains.skia.**
-dontnote org.jetbrains.skiko.**
