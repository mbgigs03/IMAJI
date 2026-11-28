# ML Kit
-keep class com.google.mlkit.** { *; }

# TensorFlow Lite
-keep class org.tensorflow.lite.** { *; }

# Supabase
-keep class io.github.jan.tennert.supabase.** { *; }

# Glide (untuk menghindari error saat menggunakan Glide)
-keep class com.bumptech.glide.** { *; }
-keep class com.github.bumptech.glide.** { *; }

# Room Database (hindari error ProGuard)
-keep class androidx.room.** { *; }
-keep class android.arch.persistence.room.** { *; }

# ARCore
-keep class com.google.ar.core.** { *; }
