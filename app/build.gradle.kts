plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.safeargs)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.learn.imajireborn" // Ganti dengan namespace kamu
    compileSdk = 35

    defaultConfig {
        applicationId = "com.learn.imajireborn" // Ganti sesuai aplikasimu
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        viewBinding = true
        compose = true
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui.graphics)
    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.gridlayout)

    implementation(
        platform("androidx.compose:compose-bom:2026.11.01")
    )

    // Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")

    // Material 3
    implementation("androidx.compose.material3:material3")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Preview tooling
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Material Design
    implementation(libs.material)

    // Lifecycle
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.runtime)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.androidx.ui.graphics.android)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    kapt(libs.room.compiler)

    // Retrofit & Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // Coroutine
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)

    // Glide & Picasso
    implementation(libs.glide)
    kapt(libs.glide.compiler)
    implementation(libs.picasso)

//    // Supabase
//    implementation(libs.supabaseKt)
//    implementation(libs.supabase.postgrest)
//    implementation(libs.supabase.storage)

    implementation("com.squareup.retrofit2:converter-moshi:2.9.0")
    implementation("com.squareup.moshi:moshi:1.15.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.0")

    // TensorFlow Lite
    implementation(libs.tensorflow.lite)
    implementation(libs.tensorflow.lite.select.tf.ops)
    implementation(libs.tensorflow.lite.support)

    // ML Kit
    implementation(libs.mlkitObjectDetection)
    implementation(libs.mlkitImageLabeling)

    // AR Core & Sceneform
//    implementation(libs.arCore)
//    implementation(libs.filament.android)
//    implementation(libs.core)

//    implementation(libs.sceneform.ux)
//    implementation(libs.sceneform.core)
//    implementation(libs.sceneform.filament)

//    implementation("com.google.ar:core:1.41.0")
    implementation("com.gorisse.thomas.sceneform:ux:1.23.0")
    implementation("com.gorisse.thomas.sceneform:core:1.23.0")
    implementation("com.google.android.filament:filament-android:1.21.1")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Jetpack Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // CameraX
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
