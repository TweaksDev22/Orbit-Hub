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
        vectorDrawables.useSupportLibrary = true

        // The channel worker that serves the catalogue and download links (see channel-worker/).
        // -PchannelUrl=... overrides it; -PappKey=... is the shared request-signing key (CI secret).
        val channelUrl = (project.findProperty("channelUrl") as String?)?.trimEnd('/') ?: "https://orbit-hub.tweaksdev22.workers.dev"
        val appKey = (project.findProperty("appKey") as String?) ?: ""
        buildConfigField("String", "CHANNEL_URL", "\"$channelUrl\"")
        buildConfigField("String", "APP_KEY", "\"$appKey\"")
    }

    // One engine (src/main), two interfaces: the phone edition and Orbit Hub TV (docs in README).
    flavorDimensions += "edition"
    productFlavors {
        create("phone") {
            dimension = "edition"
            versionCode = 5
            versionName = "1.0.4"
            buildConfigField("boolean", "TV", "false")
        }
        create("tv") {
            dimension = "edition"
            applicationIdSuffix = ".tv"
            versionCode = 1
            versionName = "1.0.0"
            buildConfigField("boolean", "TV", "true")
        }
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

    lint {
        error += "MissingTranslation"
    }

    testOptions { unitTests.isIncludeAndroidResources = true }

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

    testImplementation(libs.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.robolectric)
    testImplementation(libs.compose.ui.test.junit4)
}

// Robolectric would download its Android runtime itself, outside Gradle's cache and proxy: Gradle fetches it instead.
val robolectricRuntime: Configuration by configurations.creating { isTransitive = false }
dependencies { robolectricRuntime(libs.robolectric.android) }
val robolectricJars by tasks.registering(Sync::class) {
    from(robolectricRuntime)
    into(layout.buildDirectory.dir("robolectric"))
}
tasks.withType<Test>().configureEach {
    dependsOn(robolectricJars)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", layout.buildDirectory.dir("robolectric").get().asFile.path)
    maxHeapSize = "2g"
}
