# TRANSLIA ProGuard rules
-keepattributes *Annotation*, Signature
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
