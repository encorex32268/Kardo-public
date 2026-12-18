plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.room)
}

dependencies {
    implementation(projects.core.domain)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
