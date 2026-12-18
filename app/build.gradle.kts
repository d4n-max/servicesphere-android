plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

import java.util.Properties

android {
    namespace = "com.servicesphere"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.servicesphere.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 11
        versionName = "1.0.5"
        val localProperties = Properties().apply {
            val file = rootProject.file("local.properties")
            if (file.exists()) file.inputStream().use(::load)
        }
        val revenueCatApiKey = providers.gradleProperty("REVENUECAT_API_KEY")
            .orElse(localProperties.getProperty("REVENUECAT_API_KEY") ?: "")
            .get()
        buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatApiKey\"")
    }

    buildTypes {
        release {
            isDebuggable = false
            // Local testing only: `.\gradlew.bat installRelease -PreleaseDebugSigning=true`
            // signs the R8 release build with the debug key so it can be installed on an
            // emulator. Play rejects debug-signed bundles, and the real AAB is still signed
            // with the upload key via Android Studio > Generate Signed Bundle.
            if (providers.gradleProperty("releaseDebugSigning").orNull == "true") {
                signingConfig = signingConfigs.getByName("debug")
            }
            // R8: shrink, optimize and obfuscate release code (Play "DEX code
            // optimization" requirement). The R8 mapping file is packaged in the AAB
            // so Play Console can deobfuscate crash and ANR stack traces.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.coil.compose)
    implementation(libs.revenuecat.purchases)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.play.review)
    implementation(libs.play.review.ktx)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.appcheck)
    implementation(libs.play.services.auth)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.firebase.appcheck.debug)
    releaseImplementation(libs.firebase.appcheck.playintegrity)
}

tasks.register("verifyReleaseAppCheckProvider") {
    group = "verification"
    description = "Fails when a release artifact can resolve the Firebase App Check debug provider."
    doLast {
        val releaseArtifacts = configurations.getByName("releaseRuntimeClasspath")
            .resolvedConfiguration.resolvedArtifacts
            .map { it.moduleVersion.id.name }
        check(releaseArtifacts.none { it.contains("firebase-appcheck-debug") }) {
            "The Firebase App Check debug provider must never be packaged in release."
        }
        val releaseInitializer = file("src/release/java/com/servicesphere/appcheck/AppCheckInitializer.kt").readText()
        check("PlayIntegrityAppCheckProviderFactory" in releaseInitializer && "DebugAppCheckProviderFactory" !in releaseInitializer) {
            "Release App Check initializer must use Play Integrity only."
        }
    }
}
