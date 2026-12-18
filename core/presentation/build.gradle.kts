plugins {
    alias(libs.plugins.convention.android.library.compose)
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.assertk)
}
