# Opuix Gallery — Desktop JVM ProGuard shrinking rules
# Avoid SkiaParagraph VerifyError on JVM (method specialization rewrites interface return types)
-optimizations !method/specialization/*
-keep class com.nl8526.opuix.gallery.MainKt { public static void main(java.lang.String[]); }
-keepattributes SourceFile,LineNumberTable
-dontwarn org.jetbrains.skia.**
-dontwarn org.jetbrains.skiko.**
-dontwarn kotlinx.coroutines.**
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
