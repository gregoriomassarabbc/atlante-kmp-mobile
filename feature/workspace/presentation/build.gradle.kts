plugins {
    id("atlante.compose.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:workspace:domain"))
        implementation(project(":core:presentation"))
        implementation(project(":core:domain"))
    }
}
