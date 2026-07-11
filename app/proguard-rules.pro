# Add project specific ProGuard rules here.

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.palmettodentalstudio.smile.**$$serializer { *; }
-keepclassmembers class com.palmettodentalstudio.smile.** {
    *** Companion;
}
-keepclasseswithmembers class com.palmettodentalstudio.smile.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Ktor / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
