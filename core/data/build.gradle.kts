plugins {
    id("atlante.kmp.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":core:domain"))
    }
    sourceSets.androidMain.dependencies {
        implementation(libs.kotlinx.coroutines.android)
    }
}
