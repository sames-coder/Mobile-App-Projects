plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("com.google.dagger.hilt.android")
    kotlin("kapt")
}

android {
    namespace = "com.example.budilnikapp" // O'zingizga mos nomga o'zgartiring
    compileSdk = 35

    // 16KB alignment va Android 15 uchun eng yangi NDK
    ndkVersion = "28.0.12433566"

    defaultConfig {
        applicationId = "com.daily.smartalarm.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release imzo sozlamalari (gradle.properties faylidan oladi)
    signingConfigs {
        create("release") {
            storeFile = file(providers.gradleProperty("MY_STORE_FILE").getOrElse("keystore.jks"))
            storePassword = providers.gradleProperty("MY_STORE_PASSWORD").getOrElse("")
            keyAlias = providers.gradleProperty("MY_KEY_ALIAS").getOrElse("")
            keyPassword = providers.gradleProperty("MY_KEY_PASSWORD").getOrElse("")
        }
    }

    buildTypes {
        release {
            // Play Store talab qiladigan kod himoyasi
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    // Google API 35 uchun Java 17 ni talab qiladi
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        viewBinding = true
    }

    // 16KB Alignment muammosini hal qilish (Android 15 uchun majburiy)
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/LICENSE*"
            excludes += "META-INF/NOTICE*"
        }
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    // Core & Compose (BOM orqali barqaror versiyalar)
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("com.google.android.material:material:1.12.0")

    // Hilt (Dependency Injection)
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Room (Database - Budilnik vaqtlarini saqlash uchun)
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // WorkManager (Fondagi vazifalar uchun - Budilnik uchun juda muhim)
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // DataStore & Utilities
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.google.accompanist:accompanist-systemuicontroller:0.34.0")
    implementation("com.batoulapps.adhan:adhan:1.2.1")

    // Test
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
}