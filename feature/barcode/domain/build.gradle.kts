plugins {
    alias(libs.plugins.convention.jvm.library)
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.zxing.core)
    testImplementation(libs.assertk)
}
