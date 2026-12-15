plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.secrets)
}

// CI (see .github/workflows/build-apk.yml) overrides the version from the git
// tag / run number, e.g. ./gradlew assembleRelease -PversionCode=42 -PversionName=1.2.0
val ciVersionCode = providers.gradleProperty("versionCode").orNull?.toIntOrNull()
val ciVersionName = providers.gradleProperty("versionName").orNull?.takeIf { it.isNotBlank() }
// Providers API (not System.getenv) so values stay tracked under configuration cache.
fun ciEnv(name: String): String? = providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }

android {
    namespace = "com.kotlin_template"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.kotlin_template"
        minSdk = 26
        targetSdk = 37
        versionCode = ciVersionCode ?: 1
        versionName = ciVersionName ?: "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        // Release signing is opt-in: set RELEASE_KEYSTORE_PATH (absolute path to a
        // .keystore), RELEASE_KEYSTORE_PASSWORD, RELEASE_KEY_ALIAS and
        // RELEASE_KEY_PASSWORD in the environment (the GitHub Actions workflow does
        // this from secrets, falling back to a generated debug keystore so CI APKs
        // are installable), or drop a release.keystore in the repo root locally.
        // Without any of these the release APK stays unsigned, as before.
        val releaseStoreFile = ciEnv("RELEASE_KEYSTORE_PATH")?.let { file(it) }
            ?: rootProject.file("release.keystore").takeIf { it.isFile }
        if (releaseStoreFile != null) {
            create("releaseConfig") {
                storeFile = releaseStoreFile
                storePassword = ciEnv("RELEASE_KEYSTORE_PASSWORD") ?: ""
                keyAlias = ciEnv("RELEASE_KEY_ALIAS") ?: ""
                keyPassword = ciEnv("RELEASE_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            if (signingConfigs.findByName("releaseConfig") != null) {
                signingConfig = signingConfigs.getByName("releaseConfig")
            }
            isMinifyEnabled = true
            isShrinkResources = true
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
        compose = true
        buildConfig = true
    }
}

secrets {
    propertiesFileName = ".env"
    defaultPropertiesFileName = ".env.example"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.mlkit.vision)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.coil.compose)
    implementation(libs.mlkit.barcode.scanning)
    implementation(libs.multimult)
    implementation(libs.okhttp)
    implementation(libs.seeker.connect)
    implementation(libs.seeker.connect.compose)
    implementation(libs.zxing.core)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
