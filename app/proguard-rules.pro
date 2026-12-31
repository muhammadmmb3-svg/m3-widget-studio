# Keep Glance AppWidget receivers & action callbacks
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver
-keep class * implements androidx.glance.appwidget.action.ActionCallback
-keep class com.pulsem3.widgets.widgets.** { *; }
-keep class com.pulsem3.widgets.data.** { *; }
-keep class com.pulsem3.widgets.weather.** { *; }
-keep class com.pulsem3.widgets.ads.** { *; }

# Keep Google Mobile Ads classes
-keep public class com.google.android.gms.ads.** { public *; }
-keep public class com.google.ads.** { public *; }
-dontwarn com.google.android.gms.ads.**

# Keep DataStore preferences & coroutines metadata
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
