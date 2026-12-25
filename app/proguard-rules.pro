# Keep Firestore data models and annotations for release builds
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class com.example.data.** { *; }
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod

# OkHttp / Retrofit
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes LineNumberTable,SourceFile
