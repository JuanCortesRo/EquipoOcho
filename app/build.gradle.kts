plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.android.legacy.kapt) // requerido por DataBinding con Kotlin
    alias(libs.plugins.ksp)                 // procesador de Hilt
    alias(libs.plugins.navigation.safeargs)
    alias(libs.plugins.google.services)     // lee app/google-services.json
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.equipoocho.dogapp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.equipoocho.dogapp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        dataBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)

    // MVVM
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)

    // Navigation (Fragments)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Firebase: Authentication y Firestore
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.kotlinx.coroutines.play.services) // await() sobre las Task de Firebase

    // Inyección de dependencias
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Retrofit (API REST dog.ceo)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Imágenes (Glide) y animaciones
    implementation(libs.glide)
    implementation(libs.lottie)

    // Pruebas unitarias (src/test)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
}
