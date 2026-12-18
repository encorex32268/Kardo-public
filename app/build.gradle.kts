plugins {
    alias(libs.plugins.convention.android.application.compose)
}

val releaseKeystorePath = providers.environmentVariable("KARDO_KEYSTORE_PATH").orNull
val releaseKeystorePassword = providers.environmentVariable("KARDO_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("KARDO_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("KARDO_KEY_PASSWORD").orNull

val hasReleaseSigning = !releaseKeystorePath.isNullOrBlank() &&
    !releaseKeystorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    if (hasReleaseSigning) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.database)
    implementation(projects.core.presentation)
    implementation(projects.core.designsystem)

    implementation(projects.feature.barcode.domain)
    implementation(projects.feature.barcode.data)
    implementation(projects.feature.barcode.presentation)
    implementation(projects.feature.widget)

    implementation(platform(libs.koin.bom))
    implementation(libs.bundles.koin)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
