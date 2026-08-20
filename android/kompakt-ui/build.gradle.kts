// Ersatz für com.mudita:kompakt-ui:31.0.38-maps aus Muditas privatem Nexus.
//
// Das Original ist nicht öffentlich, aber Muditas Designsystem schon: com.mudita:MMD
// liegt auf Maven Central. Dieses Modul bildet exakt die 22 Symbole nach, die der
// Rest der App aus kompakt-ui importiert, und setzt sie — wo es geht — auf MMD auf.
// Der Namensraum ist com.mudita.kompakt.commonUi, weil eine Fundstelle die R-Klasse
// darunter erwartet (SearchHistoryScreen.kt: commonUi.R.drawable.close).
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mudita.kompakt.commonUi"
    compileSdk = 34

    defaultConfig {
        minSdk = 31
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    api(libs.mmd)
    api(libs.material3)
    api(libs.composeFoundation)
}
