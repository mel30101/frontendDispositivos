plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.proyectofinal"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.proyectofinal"
        minSdk = 26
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Retrofit (para las llamadas a la API)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Gson (para convertir JSON a objetos Java)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // Coroutines (para manejar tareas en segundo plano - necesario para Retrofit)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
}