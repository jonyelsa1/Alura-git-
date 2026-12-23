import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.lanzador.tablet"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.lanzador.tablet"
        minSdk = 29
        targetSdk = 35
        versionCode = 11
        versionName = "2.8.1"
    }

    // Clave de depuración del proyecto (no es secreta). Se versiona para que
    // cada compilación quede firmada igual y el APK se pueda actualizar encima
    // del anterior sin desinstalar ni perder favoritos y ajustes.
    signingConfigs {
        create("proyecto") {
            storeFile = file("firma/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("proyecto")
        }
        debug {
            signingConfig = signingConfigs.getByName("proyecto")
        }
    }

    // «ligero»: sin lector de notificaciones, para que Play Protect no bloquee la
    // instalación desde un archivo. «completo»: con música y contadores de avisos.
    // Mismo applicationId y firma: se puede pasar de una a otra sin desinstalar.
    flavorDimensions += "version"
    productFlavors {
        create("ligero") {
            dimension = "version"
            buildConfigField("boolean", "NOTIFICACIONES", "false")
        }
        create("completo") {
            dimension = "version"
            versionNameSuffix = "-completo"
            buildConfigField("boolean", "NOTIFICACIONES", "true")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty("roborazzi.test.record", "true")
                it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
                it.maxHeapSize = "3g"
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation(composeBom)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.15.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.46.1")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.46.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
