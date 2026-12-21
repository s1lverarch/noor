# Keep Glance ActionCallback zero-arg constructors under R8
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Keep Moshi / Retrofit models
-keepclassmembers class * {
    @com.squareup.moshi.Json *;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers @com.squareup.moshi.JsonClass class * { *; }

# Keep Car App Service & Screens
-keep class * extends androidx.car.app.CarAppService { *; }
-keep class * extends androidx.car.app.Session { *; }
-keep class * extends androidx.car.app.Screen { *; }

# Keep Media3
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

# Keep Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
