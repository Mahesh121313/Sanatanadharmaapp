// app/build.gradle.kts

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace   = "com.srirudra.astrorudra"
    compileSdk  = 35

    defaultConfig {
        applicationId             = "com.srirudra.astrorudra"
        minSdk                   = 24
        targetSdk                = 35
        versionCode              = 1
        versionName              = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Ensure .kt files under both kotlin/ and java/ are compiled
    sourceSets {
        val main by getting
        main.kotlin.srcDirs(
            "src/main/kotlin",
            "src/main/java"
        )
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core KTX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))

    // Activity + Material3
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3)

    // add this line somewhere in dependencies
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Navigation for Compose
    implementation("androidx.navigation:navigation-compose:2.7.0")

    // XML Material theme support
    implementation("com.google.android.material:material:1.10.0")

    // Compose UI
    implementation("androidx.compose.ui:ui:1.5.3")
    implementation("androidx.compose.ui:ui-graphics:1.5.3")
    implementation("androidx.compose.foundation:foundation:1.5.3")

    // Compose Tooling
    implementation(libs.androidx.ui.tooling.preview)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Compose Icons
    implementation("androidx.compose.material:material-icons-extended:1.5.3")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // ViewModel (core & Compose integration)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")

    // Retrofit + Gson converter
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp + Logging (dev)
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // Coil for Compose
    implementation("io.coil-kt:coil-compose:2.4.0")

    // Accompanist Pager (for horizontal swipe pager in Book Mode)
    implementation("com.google.accompanist:accompanist-pager:0.30.1")
    implementation("com.google.accompanist:accompanist-pager-indicators:0.30.1")

    // …any other deps you need…
}