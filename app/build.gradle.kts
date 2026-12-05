plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingPath = providers.environmentVariable("STORYFLOW_KEYSTORE_PATH").orNull
val signingStorePassword = providers.environmentVariable("STORYFLOW_KEYSTORE_PASSWORD").orNull
val signingAlias = providers.environmentVariable("STORYFLOW_KEY_ALIAS").orNull
val signingKeyPassword = providers.environmentVariable("STORYFLOW_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(signingPath, signingStorePassword, signingAlias, signingKeyPassword)
    .all { !it.isNullOrBlank() }

android {
    namespace = "com.uriel.storyflow"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.uriel.storyflow"
        minSdk = 29
        targetSdk = 37
        versionCode = providers.gradleProperty("appVersionCode").get().toInt()
        versionName = providers.gradleProperty("appVersionName").get()
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(requireNotNull(signingPath))
                storePassword = signingStorePassword
                keyAlias = signingAlias
                keyPassword = signingKeyPassword
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isDebuggable = false
            isMinifyEnabled = false
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.register("verifyReleaseSigning") {
    group = "verification"
    description = "Refuse a distributable release without all signing environment variables."
    doLast {
        check(hasReleaseSigning) {
            "Set STORYFLOW_KEYSTORE_PATH, STORYFLOW_KEYSTORE_PASSWORD, STORYFLOW_KEY_ALIAS and STORYFLOW_KEY_PASSWORD. See docs/RELEASING.md."
        }
        check(file(requireNotNull(signingPath)).isFile) { "Release keystore does not exist." }
    }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui:1.10.4")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.media3:media3-transformer:1.9.4")
    testImplementation("junit:junit:4.13.2")
}
