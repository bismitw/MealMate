plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
// Explicitly apply Firebase Google Services plugin
}

android {
    namespace = "com.example.applicationmealmate"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.applicationmealmate"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Firebase Dependencies
    implementation("com.google.firebase:firebase-auth:22.3.1")
    implementation("com.google.firebase:firebase-database:20.3.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // AndroidX Core
    implementation("androidx.core:core-ktx:1.9.0")

    implementation ("com.github.bumptech.glide:glide:4.12.0")  // Add Glide
    annotationProcessor ("com.github.bumptech.glide:compiler:4.12.0")  // Add Glide annotation processor
    implementation ("com.google.code.gson:gson:2.8.8")
    implementation ("androidx.core:core:1.12.0")


}
