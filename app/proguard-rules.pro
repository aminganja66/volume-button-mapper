# Volume Button Mapper ProGuard rules

# Keep accessibility service class name (referenced by manifest)
-keep class com.volmapper.app.accessibility.VolumeButtonAccessibilityService { *; }

# Keep boot receiver
-keep class com.volmapper.app.receivers.BootReceiver { *; }

# Keep data model classes for DataStore serialization
-keep class com.volmapper.app.models.** { *; }
-keep enum com.volmapper.app.models.** { *; }
-keep enum com.volmapper.app.actions.ActionType { *; }

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# DataStore
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
