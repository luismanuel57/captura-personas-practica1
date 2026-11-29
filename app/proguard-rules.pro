# Add project specific ProGuard rules here.
# Keep kotlinx.serialization generated classes and Supabase models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }

-keep,includedescriptorclasses class mx.edu.utc.capturapersonas.**$$serializer { *; }
-keepclassmembers class mx.edu.utc.capturapersonas.** {
    *** Companion;
}
-keepclasseswithmembers class mx.edu.utc.capturapersonas.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class mx.edu.utc.capturapersonas.** { *; }

# Supabase / Ktor / serialization runtime
-dontwarn org.slf4j.impl.StaticLoggerBinder
-keep class io.ktor.** { *; }
-keep class io.github.jan.supabase.** { *; }
