plugins {
    alias(libs.plugins.convention.android.library)
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.database)
    implementation(projects.feature.barcode.domain)
    implementation(libs.androidx.datastore.preferences.core)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.assertk)
}
