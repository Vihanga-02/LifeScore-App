import org.gradle.api.JavaVersion

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.lifescore"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.lifescore"
        minSdk = 24
        targetSdk = 36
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

    // Keeping your specified Java/Kotlin compatibility targets
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    //
    // 1. Core and UI Dependencies (Using Version Catalog 'libs')
    //

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    //
    // 2. Custom Dependencies (Converted to Kotlin DSL: implementation("group:artifact:version"))
    //

    // Fragment, RecyclerView, and CardView
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // ViewModel and LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

    // Work Manager for background tasks
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Charts for mood trends (MPAndroidChart)
    // NOTE: This library requires the JitPack repository.
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Lottie for animations
    implementation("com.airbnb.android:lottie:6.1.0")

    // Circular Progress Bar
    implementation("com.mikhaellopez:circularprogressbar:3.1.0")

    //
    // 3. Testing Dependencies (Using Version Catalog 'libs')
    //

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
