# IPV-POS: reglas de ProGuard/R8 (Stack y Compose traen sus propias reglas)
-keepclassmembers class com.ipv.pos.** { *; }
-dontwarn org.slf4j.**

# kotlinx.serialization (settings, payloads outbox, licencia)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <methods>;
}
-keep,includedescriptorclasses class com.ipv.pos.**$$serializer { *; }
-dontwarn kotlinx.serialization.**

# Tink (Ed25519 license verification)
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# SQLCipher / SQLite
-keep class net.zetetic.** { *; }
-dontwarn net.zetetic.**
