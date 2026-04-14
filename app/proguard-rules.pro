-keep class com.smishguard.app.database.** { *; }
-keep class com.smishguard.app.models.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keepclassmembers class ** {
    @com.google.gson.annotations.SerializedName <fields>;
}
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
