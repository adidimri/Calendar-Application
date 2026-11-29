// Calendar widget based on Custom-Calendar-View by Nilanchala Panigrahy (StackTips), Apache-2.0.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.stacktips.calendarview"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation(libs.junit)
}
