plugins {
    id("atlante.compose.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:cards:domain"))
        implementation(project(":core:presentation"))
        implementation(project(":core:domain"))
    }
}
