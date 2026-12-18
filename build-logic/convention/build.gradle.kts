plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.androidx.room.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "com.lihan.kardo.convention.android.application"
            implementationClass = "com.lihan.kardo.convention.AndroidApplicationConventionPlugin"
        }
        register("androidApplicationCompose") {
            id = "com.lihan.kardo.convention.android.application.compose"
            implementationClass = "com.lihan.kardo.convention.AndroidApplicationComposeConventionPlugin"
        }
        register("jvmLibrary") {
            id = "com.lihan.kardo.convention.jvm.library"
            implementationClass = "com.lihan.kardo.convention.JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "com.lihan.kardo.convention.android.library"
            implementationClass = "com.lihan.kardo.convention.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "com.lihan.kardo.convention.android.library.compose"
            implementationClass = "com.lihan.kardo.convention.AndroidLibraryComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "com.lihan.kardo.convention.android.feature"
            implementationClass = "com.lihan.kardo.convention.AndroidFeatureConventionPlugin"
        }
        register("androidRoom") {
            id = "com.lihan.kardo.convention.android.room"
            implementationClass = "com.lihan.kardo.convention.AndroidRoomConventionPlugin"
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
