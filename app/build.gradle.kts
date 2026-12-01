plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
}

val mapboxToken = providers.environmentVariable("MAPBOX_PUBLIC_TOKEN").orNull
require(mapboxToken == null || mapboxToken.matches(Regex("pk\\.[A-Za-z0-9_.-]+"))) {
    "MAPBOX_PUBLIC_TOKEN must be a public Mapbox token."
}

android {
    namespace = "com.rentnear.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.rentnear.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        if (mapboxToken != null) {
            resValue("string", "mapbox_access_token", mapboxToken)
        }
    }

    buildFeatures {
        compose = true
        resValues = mapboxToken != null
    }

    sourceSets.named("main") {
        kotlin.directories += if (mapboxToken == null) "src/noMap/kotlin" else "src/mapbox/kotlin"
    }

    sourceSets.named("androidTest") {
        assets.directories += rootProject.file("data").absolutePath
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.room.runtime)
    implementation(libs.hilt.android)
    ksp(libs.room.compiler)
    ksp(libs.hilt.compiler)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.junit)
    if (mapboxToken != null) {
        implementation(libs.mapbox.android)
        implementation(libs.mapbox.compose)
    }
}
