plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.ksp.api)
}

kotlin {
    jvmToolchain(11)
}
