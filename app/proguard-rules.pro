# FrostGauge ProGuard / R8 Full-Mode Rules

-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.frostgauge.domain.**$$serializer { *; }
-keepclassmembers class com.northfield.frostgauge.domain.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.frostgauge.domain.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep class com.northfield.frostgauge.data.local.** { *; }

# ViewModel & AndroidViewModel reflection safety
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application, ...);
}

# Jetpack Glance Widget
-keep class com.northfield.frostgauge.widget.** { *; }

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase & Credentials
-keep class com.google.firebase.** { *; }
-keep class androidx.credentials.** { *; }
