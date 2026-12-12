plugins {
    id("atlante.compose.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(project(":core:domain"))
        api(libs.androidx.lifecycle.viewmodelCompose)
    }
}
