plugins {
    kotlin("multiplatform") version "1.9.0"
    id("com.android.library") version "7.4.0"
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions.jvmTarget = "17"
        }
    }

    // iOS targets (enable for iOS integration)
    iosArm64()
    iosSimulatorArm64()
    iosX64()


    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.0")
            }
        }
        val androidMain by getting {
            dependencies {
                implementation("androidx.activity:activity-compose:1.7.0")
                implementation("androidx.compose.ui:ui:1.4.0")
                implementation("androidx.compose.material3:material3:1.1.0")
            }
        }
        val iosMain by creating {
            dependencies {
                // add iOS-specific dependencies if needed
            }
        }
    }
}

android {
    compileSdk = 34
    namespace = "com.example.kmp_module"
    defaultConfig {
        minSdk = 24
    }
}
