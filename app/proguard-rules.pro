-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*
-keep class com.pocketide.app.data.model.** { *; }
-keep class com.pocketide.app.data.api.** { *; }
-dontwarn org.eclipse.jgit.**
-dontwarn javax.naming.**
-dontwarn org.ietf.jgss.**
-dontwarn java.lang.management.**
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
