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

# Apache POI (DOCX export): keep OOXML schema classes used via reflection.
-keep class org.apache.poi.** { *; }
-dontwarn org.apache.poi.**
-dontwarn org.openxmlformats.**
-dontwarn org.apache.xmlbeans.**
-dontwarn org.apache.commons.**
-dontwarn javax.xml.**
-dontwarn org.w3c.dom.**
-dontwarn aQute.bnd.annotation.**
-dontwarn org.apache.logging.log4j.**
-dontwarn org.apache.logging.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn java.awt.**
-dontwarn org.osgi.**
-dontwarn com.graphbuilder.**

# OkHttp and Okio ship consumer rules; silence optional servlet/conscrypt refs.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**

# EncryptedSharedPreferences (Security-Crypto) keeps its own consumer rules.

# R8 reports the missing optional classes above even under -dontwarn, so silence
# all such warnings and let R8 continue with best-effort shrinking. The classes
# in question are annotation/SPI/AWT types never reflectively loaded at runtime.
-ignorewarnings

# --- Rules for a future minified build (isMinifyEnabled = true) ---
# Type-safe navigation resolves @Serializable route serializers at startup
# (SplashRoute etc. in core/navigation/Routes.kt); keep them intact.
-keepattributes *Annotation*, InnerClasses, EnclosingMethod
-keep class com.quillora.novelwriter.core.navigation.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class kotlinx.serialization.** {
    kotlinx.serialization.KSerializer serializer(...);
}
# AutoBackupWorker is instantiated reflectively by WorkManager.
-keep class com.quillora.novelwriter.data.work.** extends androidx.work.ListenableWorker { *; }
