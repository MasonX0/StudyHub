plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    kotlin("plugin.serialization") version "2.0.21"
}

android {
    namespace = "ru.sdevo09.chats"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 24 }
    buildFeatures { compose = true }
}

dependencies {
    implementation("io.coil-kt:coil-compose:2.7.0")
    testImplementation(libs.junit)
    implementation(project(":core:design-system"))
    implementation(project(":feature:notes"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation("io.insert-koin:koin-compose-viewmodel:4.2.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("com.squareup.okhttp3:okhttp-sse:3.14.9")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
}
