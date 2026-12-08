# Keep kotlinx.serialization metadata and generated serializers for type-safe navigation.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.quillora.novelwriter.**$$serializer { *; }
-keepclassmembers class com.quillora.novelwriter.** {
    *** Companion;
}
-keepclasseswithmembers class com.quillora.novelwriter.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Coroutines
-dontwarn kotlinx.coroutines.debug.**

# EncryptedSharedPreferences (Security-Crypto) keeps its own consumer rules.
