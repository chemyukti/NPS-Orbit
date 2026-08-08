# ---- WebView JavaScript bridge (must survive R8) ----
-keepclassmembers class com.npsorbit.app.MainActivity$AndroidBridge {
    public *;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Keep any @JavascriptInterface methods everywhere
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# ---- Google Mobile Ads (AdMob) ----
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.internal.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

# ---- ML Kit on-device translation ----
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_translate.** { *; }
-dontwarn com.google.mlkit.**

# ---- Google Play in-app update ----
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# ---- Keep source line numbers for readable crash reports, hide file names ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
