# Keep Kotlinx Serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.casaoro.studio.**$$serializer { *; }
-keepclassmembers class com.casaoro.studio.** {
    *** Companion;
}
