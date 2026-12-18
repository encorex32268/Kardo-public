# Keep zero-argument constructors of Jetpack Glance ActionCallback implementations
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Keep zero-argument constructors of WorkManager InputMerger implementations
# (androidx.work:work-runtime:2.7.1 consumer rule omits <init>() under R8 full mode)
-keep class * extends androidx.work.InputMerger {
    public <init>();
}

# Keep GlanceAppWidget subclass names stable across releases for GlanceAppWidgetManager DataStore keys
-keepnames class * extends androidx.glance.appwidget.GlanceAppWidget
