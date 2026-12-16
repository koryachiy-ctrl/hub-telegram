plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val envApiId = System.getenv("TELEGRAM_API_ID")?.toIntOrNull() ?: 0
val envApiHash = System.getenv("TELEGRAM_API_HASH") ?: ""

android {
    namespace = "com.dinakataeva.hubtelegram"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dinakataeva.hubtelegram"
        minSdk = 26
        targetSdk = 35
        // Версия приложения зафиксирована по требованию и не меняется при обновлениях
        versionCode = 260627
        versionName = "26.06.27"

        buildConfigField("String", "APP_AUTHOR", "\"моя любовь Dina kataeva\"")
        buildConfigField("int", "TELEGRAM_API_ID", envApiId.toString())
        buildConfigField("String", "TELEGRAM_API_HASH", "\"$envApiHash\"")

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
        }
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("io.github.tdlib-android:core:0.1.4")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
