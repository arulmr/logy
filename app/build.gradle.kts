import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import groovy.json.JsonSlurper

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "app.logy"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.logy"
        minSdk = 26
        targetSdk = 35
        versionCode = 24
        versionName = "5.0.0"

        // Optional. These Firebase Android client values are public configuration.
        val config = project.file("google-services.json")
        if (config.isFile) {
            val payload = JsonSlurper().parse(config) as Map<*, *>
            val projectInfo = payload["project_info"] as Map<*, *>
            val clients = (payload["client"] as List<*>).filterIsInstance<Map<*, *>>()
            val client = clients.firstOrNull {
                val info = it["client_info"] as Map<*, *>
                val androidInfo = info["android_client_info"] as? Map<*, *>
                androidInfo?.get("package_name") == "app.logy"
            } ?: error("google-services.json must include the Android app app.logy")
            val info = client["client_info"] as Map<*, *>
            val apiKey = (client["api_key"] as List<*>).filterIsInstance<Map<*, *>>().first()
            resValue("string", "google_app_id", info.getValueAny("mobilesdk_app_id"))
            resValue("string", "google_api_key", apiKey.getValueAny("current_key"))
            resValue("string", "project_id", projectInfo.getValueAny("project_id"))
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        resValues = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    kapt("androidx.room:room-compiler:2.7.2")
    implementation(platform("com.google.firebase:firebase-bom:34.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}

fun Map<*, *>.getValueAny(key: String): String =
    (this[key] as? String)?.takeIf { it.isNotBlank() } ?: error("Missing Firebase setting: $key")
