plugins {
    id("atlante.compose.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:labels:domain"))
        implementation(project(":core:presentation"))
        implementation(project(":core:domain"))
    }
}
