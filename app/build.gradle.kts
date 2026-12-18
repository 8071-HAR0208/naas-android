import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.dagger.hilt)
    alias(libs.plugins.google.devtools.ksp)
}

android {
    val signingProperties = Properties().apply {
        val signingFile = rootProject.file("signing.properties")
        if (signingFile.exists()) FileInputStream(signingFile).use { load(it) }
    }
    val signingFile = rootProject.file("signing.properties")
    val portfolioSigningConfig = if (signingFile.exists()) {
        val requiredProperties = listOf(
            "PORTFOLIO_KEYSTORE",
            "PORTFOLIO_STORE_PASSWORD",
            "PORTFOLIO_ALIAS",
            "PORTFOLIO_KEY_PASSWORD"
        )
        val missingProperties = requiredProperties.filter { signingProperties.getProperty(it) == null }
        require(missingProperties.isEmpty()) {
            "Missing ${missingProperties.joinToString()} in signing.properties"
        }
        signingConfigs.create("portfolio") {
            storeFile = file(signingProperties.getProperty("PORTFOLIO_KEYSTORE"))
            storePassword = signingProperties.getProperty("PORTFOLIO_STORE_PASSWORD")
            keyAlias = signingProperties.getProperty("PORTFOLIO_ALIAS")
            keyPassword = signingProperties.getProperty("PORTFOLIO_KEY_PASSWORD")
        }
    } else {
        null
    }

    namespace = "com.omarjarid.noasanapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.omarjarid.noasanapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.1-demo"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            signingConfig = portfolioSigningConfig
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.timber)
    implementation(libs.core.splashscreen)

    implementation(project(":data"))

    ksp(libs.hilt.compiler)
}