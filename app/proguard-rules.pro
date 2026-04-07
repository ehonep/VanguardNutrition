# Vanguard Nutrition ProGuard Rules

# Keep Room entities
-keep class com.vanguard.nutrition.data.model.** { *; }

# Keep Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep Gson serialization
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Keep Health Connect
-keep class androidx.health.connect.** { *; }
