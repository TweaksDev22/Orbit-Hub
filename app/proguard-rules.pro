# Orbit Hub keeps no reflective code of its own: the models are read with org.json (platform API) and the
# WorkManager worker, Activity, Application and BroadcastReceiver are kept by AGP through the manifest.

# OkHttp optional platform integrations that are not on Android.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
