import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "app.orbit.hub"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.orbit.hub"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.2"
        vectorDrawables.useSupportLibrary = true

        // The channel worker that serves the catalogue and download links (see channel-worker/).
        // -PchannelUrl=... overrides it; -PappKey=... is the shared request-signing key (CI secret).
        val channelUrl = (project.findProperty("channelUrl") as String?)?.trimEnd('/') ?: "https://orbit-hub.tweaksdev22.workers.dev"
        val appKey = (project.findProperty("appKey") as String?) ?: ""
        buildConfigField("String", "CHANNEL_URL", "\"$channelUrl\"")
        buildConfigField("String", "APP_KEY", "\"$appKey\"")
    }

    signingConfigs {
        // CI signs the APK itself afterwards; a debug key keeps the release build installable.
        getByName("debug")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (project.hasProperty("signAsDebug")) signingConfig = signingConfigs.getByName("debug")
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

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "DebugProbesKt.bin", "META-INF/DEPENDENCIES", "META-INF/LICENSE*", "META-INF/NOTICE*")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.ktx)
    implementation(libs.appcompat)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.splash.screen)
    implementation(libs.preferences.datastore)
    implementation(libs.work.runtime)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.haze)
    implementation(libs.haze.materials)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    debugImplementation(libs.compose.ui.tooling)
}
